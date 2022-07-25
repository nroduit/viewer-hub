package org.weasis.manager.back.service.impl;

import java.io.Serializable;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.weasis.manager.back.entity.ModuleEntity;
import org.weasis.manager.back.entity.PreferenceEntity;
import org.weasis.manager.back.entity.ProfileEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.model.WeasisModule;
import org.weasis.manager.back.repository.ModuleRepository;
import org.weasis.manager.back.repository.PreferenceRepository;
import org.weasis.manager.back.repository.ProfileRepository;
import org.weasis.manager.back.repository.TargetRepository;
import org.weasis.manager.back.repository.specification.PreferenceByUserProfileModuleSpecification;
import org.weasis.manager.back.service.ModuleService;
import org.weasis.manager.back.util.MDCUtil;

/**
 * CRUD (Create, Read, Update and Delete) methods for Weasis Modules
 */
@Service
@Transactional
public class ModuleServiceImpl implements ModuleService, Serializable {

	private static final long serialVersionUID = -2271967328590714083L;

	private static final Logger LOGGER = LoggerFactory.getLogger(ModuleServiceImpl.class);

	// Repositories
	private final PreferenceRepository preferenceRepository;

	private final ModuleRepository moduleRepository;

	private final ProfileRepository profileRepository;

	private final TargetRepository targetRepository;

	/**
	 * Autowired constructor
	 * @param preferenceRepository Preference Repository
	 * @param moduleRepository Module Repository
	 * @param profileRepository Profile Repository
	 */
	@Autowired
	public ModuleServiceImpl(final PreferenceRepository preferenceRepository, final ModuleRepository moduleRepository,
			final ProfileRepository profileRepository, final TargetRepository targetRepository) {
		this.preferenceRepository = preferenceRepository;
		this.moduleRepository = moduleRepository;
		this.profileRepository = profileRepository;
		this.targetRepository = targetRepository;
	}

	public void createWeasisModule() {
		// TODO
	}

	/**
	 * Returns the list of all Weasis Modules found for a User and a Weasis Profile (name)
	 * @param user User
	 * @param profileName Profile Name
	 * @return the list of all Weasis Modules found for a User and a Weasis Profile
	 * @throws SQLException
	 */
	@Override
	public List<WeasisModule> readWeasisModules(String user, String profileName) throws SQLException {
		Instant tStart = Instant.now();

		MDCUtil.startDBOperationLogging("readWeasisModules", user, profileName);

		// Get all the module ids
		List<Long> modulesIds = moduleRepository.findAll().stream().map(ModuleEntity::getId)
				.collect(Collectors.toList());

		// Get the profile corresponding to the name requested
		ProfileEntity profile = profileRepository.findByName(profileName);

		// Get the target corresponding to the name requested
		TargetEntity target = targetRepository.findByNameIgnoreCase(user);

		// Create the specification to query the preference table
		Specification<PreferenceEntity> preferenceSpecification = new PreferenceByUserProfileModuleSpecification(
				target.getId(), profile.getId(), modulesIds);

		// Apply the specification to retrieve results
		List<PreferenceEntity> preferences = preferenceRepository.findAll(Specification.where(preferenceSpecification));

		// Transform preference entities into WeasisModule
		List<WeasisModule> weasisModules = preferences.stream()
				.map(p -> new WeasisModule(p.getModule().getId(), p.getModule().getName()))
				.collect(Collectors.toList());

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);

		return weasisModules;
	}

	public void updateWeasisModule() {
		// TODO
	}

	public void deleteWeasisModule() {
		// TODO
	}

}
