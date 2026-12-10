/*
 *  Copyright (c) 2022-2026 Weasis Team and other contributors.
 *
 *  This program and the accompanying materials are made available under the terms of the Eclipse
 *  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 *  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.viewer.hub.back.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.viewer.hub.back.entity.ModuleEntity;
import org.viewer.hub.back.entity.PreferenceEntity;
import org.viewer.hub.back.entity.ProfileEntity;
import org.viewer.hub.back.entity.TargetEntity;
import org.viewer.hub.back.enums.OperationType;
import org.viewer.hub.back.enums.TargetType;
import org.viewer.hub.back.repository.ModuleRepository;
import org.viewer.hub.back.repository.PreferenceRepository;
import org.viewer.hub.back.repository.ProfileRepository;
import org.viewer.hub.back.repository.TargetRepository;
import org.viewer.hub.back.repository.specification.PreferenceByUserProfileModuleSpecification;
import org.viewer.hub.back.service.ApplicationPreferenceService;
import org.viewer.hub.back.util.StringUtil;
import org.viewer.hub.back.util.XmlUtil;

import java.io.Serializable;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

/**
 * CRUD (Create, Read, Update and Delete) methods for Weasis Application Preferences
 */
@Service
@Transactional
@Slf4j
public class ApplicationPreferenceServiceImpl implements ApplicationPreferenceService, Serializable {

	private static final long serialVersionUID = -4268671207559252688L;

	private static final String WEASIS_MODULE_FOR_WEASIS_APPLICATION = "weasis";

	// Repositories
	private final PreferenceRepository preferenceRepository;

	private final ProfileRepository profileRepository;

	private final ModuleRepository moduleRepository;

	private final TargetRepository targetRepository;

	/**
	 * Autowired constructor with parameters
	 * @param preferenceRepository Preference Repository
	 * @param profileRepository Profile Repository
	 * @param moduleRepository Module Repository
	 */
	@Autowired
	public ApplicationPreferenceServiceImpl(PreferenceRepository preferenceRepository,
			ProfileRepository profileRepository, ModuleRepository moduleRepository, TargetRepository targetRepository) {
		this.preferenceRepository = preferenceRepository;
		this.profileRepository = profileRepository;
		this.moduleRepository = moduleRepository;
		this.targetRepository = targetRepository;
	}

	@Override
	public void createWeasisPreferences(String user, String profileName, String moduleName, String preferences)
			throws SQLException {
		user = StringUtil.normalizeTargetName(user);

		// Check if we have a profile and module entities (case-insensitive)
		Optional<ModuleEntity> module = this.moduleRepository.resolveByName(moduleName);
		Optional<ProfileEntity> profile = this.profileRepository.resolveByName(profileName);
		if (module.isPresent() && profile.isPresent()) {
			// Save a new preference in DB
			this.preferenceRepository.save(
					this.buildNewApplicationPreference(user, profile.get().getId(), module.get().getId(), preferences));
		}
	}

	@Override
	public String readWeasisPreferences(String user, String profileName, String moduleName, boolean prettyPrint)
			throws SQLException {
		user = StringUtil.normalizeTargetName(user);
		moduleName = resolveModule(moduleName);

		// Retrieve Preference By User/Module/Profile names
		PreferenceEntity preference = this.retrievePreferenceByUserModuleProfileNames(user, moduleName, profileName);

		// Get the preference content
		String preferenceContent = preference != null ? preference.getContent() : null;

		if (preferenceContent != null && prettyPrint) {
			preferenceContent = XmlUtil.prettyPrint(preferenceContent);
		}

		return preferenceContent;
	}

	@Override
	public String readWeasisPreferences(String user, String profileName, String moduleName) throws SQLException {
		return this.readWeasisPreferences(user, profileName, moduleName, false);
	}

	@Override
	public OperationType updateWeasisPreferences(String user, String profileName, String moduleName, String preferences)
			throws SQLException {
		user = StringUtil.normalizeTargetName(user);
		OperationType operationType;
		moduleName = resolveModule(moduleName);

		// Profile and module names are case-insensitive: only create them when no entry
		// matches the name ignoring case, to avoid duplicates such as "test" and "TEST"
		if (this.moduleRepository.resolveByName(moduleName).isEmpty()) {
			ModuleEntity entity = new ModuleEntity();
			entity.setName(moduleName);
			this.moduleRepository.save(entity);
		}

		if (this.profileRepository.resolveByName(profileName).isEmpty()) {
			ProfileEntity profileEntity = new ProfileEntity();
			profileEntity.setName(profileName);
			this.profileRepository.save(profileEntity);
		}

		// Target lookup is case-insensitive: do not rely on a case-sensitive existence
		// check
		PreferenceEntity preference = this.retrievePreferenceByUserModuleProfileNames(user, moduleName, profileName);
		if (preference == null || preference.getId() == null) {
			this.createWeasisPreferences(user, profileName, moduleName, preferences);
			operationType = OperationType.CREATION;
		}
		else {
			preference.setContent(preferences);
			preference.setUpdateDate(LocalDateTime.now());
			this.preferenceRepository.save(preference);
			operationType = OperationType.UPDATE;
		}

		return operationType;
	}

	/**
	 * Resolve the module name: blank module means Weasis application preferences
	 * @param moduleName Module name
	 * @return Module name or the default Weasis application module
	 */
	private static String resolveModule(String moduleName) {
		return moduleName == null || moduleName.isBlank() ? WEASIS_MODULE_FOR_WEASIS_APPLICATION : moduleName;
	}

	/**
	 * Create a new preference entity
	 * @param user User
	 * @param profileId Profile Id
	 * @param moduleId Module Id
	 * @param preference Preference value
	 * @return Preference entity to save
	 * @throws SQLException
	 */
	private PreferenceEntity buildNewApplicationPreference(String user, Long profileId, Long moduleId,
			String preference) throws SQLException {
		PreferenceEntity preferenceEntity = new PreferenceEntity();

		// Find existing target or build new one
		TargetEntity targetEntity;
		Optional<TargetEntity> optionalTargetEntity = this.targetRepository.findOptionalByNameIgnoreCase(user);
		if (optionalTargetEntity.isPresent()) {
			targetEntity = optionalTargetEntity.get();
		}
		else {
			targetEntity = new TargetEntity();
			targetEntity.setName(user);
			targetEntity.setType(TargetType.USER);
			targetEntity = targetRepository.saveAndFlush(targetEntity);
			LOG.info("User %s has been created as USER target".formatted(user));
		}

		// Build preference
		preferenceEntity.setTarget(targetEntity);
		preferenceEntity.setProfile(this.profileRepository.findById(profileId).orElseThrow(SQLException::new));
		preferenceEntity.setModule(this.moduleRepository.findById(moduleId).orElseThrow(SQLException::new));
		preferenceEntity.setContent(preference);
		preferenceEntity.setCreationDate(LocalDateTime.now());
		preferenceEntity.setUpdateDate(LocalDateTime.now());
		return preferenceEntity;
	}

	/**
	 * Retrieve Preference By User/Module/Profile names
	 * @param user User
	 * @param moduleName Module Name
	 * @param profileName Profile Name
	 * @return PreferenceEntity found
	 */
	private PreferenceEntity retrievePreferenceByUserModuleProfileNames(String user, String moduleName,
			String profileName) {
		// Get the module corresponding to the name requested (case-insensitive)
		ModuleEntity module = this.moduleRepository.resolveByName(moduleName).orElse(null);
		// Get the profile corresponding to the name requested (case-insensitive)
		ProfileEntity profile = this.profileRepository.resolveByName(profileName).orElse(null);
		// Get the target corresponding to the name requested
		TargetEntity target = this.targetRepository.findOptionalByNameIgnoreCase(user).orElse(null);

		Optional<PreferenceEntity> oPreference = Optional.empty();

		if (module != null && profile != null && target != null) {

			// Create the specification to query the preference table
			Specification<PreferenceEntity> preferenceSpecification = new PreferenceByUserProfileModuleSpecification(
					target.getId(), profile.getId(), Collections.singletonList(module.getId()));

			// Apply the specification to retrieve results
			oPreference = this.preferenceRepository.findOne(Specification.where(preferenceSpecification));
		}

		// Return the entity found
		return oPreference.orElse(null);
	}

}
