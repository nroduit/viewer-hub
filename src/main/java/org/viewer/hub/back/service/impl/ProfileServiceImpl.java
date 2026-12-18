/*
 *  Copyright (c) 2022-2025 Weasis Team and other contributors.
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.viewer.hub.back.entity.PreferenceEntity;
import org.viewer.hub.back.entity.ProfileEntity;
import org.viewer.hub.back.model.WeasisProfile;
import org.viewer.hub.back.repository.PreferenceRepository;
import org.viewer.hub.back.repository.ProfileRepository;
import org.viewer.hub.back.service.ProfileService;
import org.viewer.hub.back.util.StringUtil;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CRUD (Create, Read, Update and Delete) methods for Weasis Profiles
 */
@Service
@Transactional
@Slf4j
public class ProfileServiceImpl implements ProfileService, Serializable {

	private static final long serialVersionUID = -7924858773898049216L;

	private static final int NAME_MAX_LENGTH = 100;

	// Repositories
	private final ProfileRepository profileRepository;

	private final PreferenceRepository preferenceRepository;

	@Autowired
	public ProfileServiceImpl(ProfileRepository profileRepository, PreferenceRepository preferenceRepository) {
		this.profileRepository = profileRepository;
		this.preferenceRepository = preferenceRepository;
	}

	@Override
	public List<WeasisProfile> readProfiles(String user) throws SQLException {
		// Get the list of all preferences with the user name in parameter
		List<PreferenceEntity> preferenceEntities = this.preferenceRepository
			.findByTargetName(StringUtil.normalizeTargetName(user));

		// Get the distinct list of all profiles from the selected preferences
		return preferenceEntities.stream()
			.map(preferenceEntity -> new WeasisProfile(preferenceEntity.getProfile().getId(),
					preferenceEntity.getProfile().getName()))
			.distinct()
			.toList();
	}

	@Override
	public List<WeasisProfile> retrieveAllProfiles() throws SQLException {
		LOG.debug("getAllProfiles");
		return this.profileRepository.findAll().stream().map(p -> new WeasisProfile(p.getId(), p.getName())).toList();
	}

	@Override
	public WeasisProfile createProfile(String name) {
		String validName = this.validateName(name, null);
		ProfileEntity profile = new ProfileEntity();
		profile.setName(validName);
		ProfileEntity saved = this.profileRepository.save(profile);
		return new WeasisProfile(saved.getId(), saved.getName());
	}

	@Override
	public WeasisProfile updateProfile(Long id, String name) {
		ProfileEntity profile = this.profileRepository.findById(id)
			.orElseThrow(() -> new IllegalArgumentException("Profile not found"));
		profile.setName(this.validateName(name, id));
		ProfileEntity saved = this.profileRepository.save(profile);
		return new WeasisProfile(saved.getId(), saved.getName());
	}

	@Override
	public void deleteProfile(Long id) {
		long count = this.countPreferences(id);
		if (count > 0) {
			throw new IllegalStateException("Profile is used by %d preference(s)".formatted(count));
		}
		this.profileRepository.deleteById(id);
	}

	@Override
	public long countPreferences(Long id) {
		return this.preferenceRepository.countByProfileId(id);
	}

	@Override
	public boolean isNameAlreadyUsed(String name, Long excludedId) {
		String trimmed = name == null ? "" : name.trim();
		return excludedId == null ? this.profileRepository.existsByNameIgnoreCase(trimmed)
				: this.profileRepository.existsByNameIgnoreCaseAndIdNot(trimmed, excludedId);
	}

	private String validateName(String name, Long excludedId) {
		String trimmed = name == null ? "" : name.trim();
		if (trimmed.isEmpty()) {
			throw new IllegalArgumentException("Profile name is required");
		}
		if (trimmed.length() > NAME_MAX_LENGTH) {
			throw new IllegalArgumentException("Profile name must not exceed %d characters".formatted(NAME_MAX_LENGTH));
		}
		if (this.isNameAlreadyUsed(trimmed, excludedId)) {
			throw new IllegalArgumentException("Profile '%s' already exists".formatted(trimmed));
		}
		return trimmed;
	}

}
