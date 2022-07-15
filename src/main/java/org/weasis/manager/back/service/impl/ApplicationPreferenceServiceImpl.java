package org.weasis.manager.back.service.impl;

import java.io.Serializable;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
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
import org.weasis.manager.back.enums.OperationType;
import org.weasis.manager.back.repository.ModuleRepository;
import org.weasis.manager.back.repository.PreferenceRepository;
import org.weasis.manager.back.repository.ProfileRepository;
import org.weasis.manager.back.repository.TargetRepository;
import org.weasis.manager.back.repository.specification.PreferenceByUserProfileModuleSpecification;
import org.weasis.manager.back.service.ApplicationPreferenceService;
import org.weasis.manager.back.util.MDCUtil;
import org.weasis.manager.back.util.XmlUtil;

/**
 * CRUD (Create, Read, Update and Delete) methods for Weasis Application Preferences
 */
@Service
@Transactional
public class ApplicationPreferenceServiceImpl implements ApplicationPreferenceService, Serializable {

	private static final long serialVersionUID = -4268671207559252688L;

	private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationPreferenceServiceImpl.class);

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

	/**
	 * Add new Weasis Preferences
	 * @param user User identifier
	 * @param profileName Weasis Profile
	 * @param moduleName Weasis Module
	 * @param preferences Preferences
	 * @throws SQLException
	 */
	@Override
	public void createWeasisPreferences(String user, String profileName, String moduleName, String preferences)
			throws SQLException {
		Instant tStart = Instant.now();

		// Check if we have a profile and module entities
		if (moduleRepository.existsByName(moduleName) && profileRepository.existsByName(profileName)) {
			Long profileId = profileRepository.findByName(profileName).getId();
			Long moduleId = moduleRepository.findByName(moduleName).getId();

			MDCUtil.startDBOperationLogging("createWeasisPreferences", user, profileId.toString(), moduleId.toString(),
					preferences);

			// Save a new preference in DB
			preferenceRepository.save(buildNewApplicationPreference(user, profileId, moduleId, preferences));

			MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		}
	}

	/**
	 * Returns the Preferences for a User, a Weasis Profile and a Weasis Module OR null if
	 * no preferences is found If no module name is transmitted then we assume that the
	 * request concerns the Weasis Application (module=weasis)
	 * @param user User identifier
	 * @param profileName Weasis Profile
	 * @param moduleName Weasis Module
	 * @param prettyPrint Pretty Print flag
	 * @return the Preferences for a User, a Weasis Profile and a Weasis Module OR null if
	 * no preferences is found
	 * @throws SQLException
	 */
	@Override
	public String readWeasisPreferences(String user, String profileName, String moduleName, boolean prettyPrint)
			throws SQLException {
		Instant tStart = Instant.now();

		moduleName = (moduleName != null) ? moduleName : WEASIS_MODULE_FOR_WEASIS_APPLICATION;

		MDCUtil.startDBOperationLogging("readWeasisPreferences", user, profileName, moduleName);

		// Retrieve Preference By User/Module/Profile names
		PreferenceEntity preference = retrievePreferenceByUserModuleProfileNames(user, moduleName, profileName);

		// Get the preference content
		String preferenceContent = preference != null ? preference.getContent() : null;

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);

		if (preferenceContent != null && prettyPrint) {
			preferenceContent = XmlUtil.prettyPrint(preferenceContent);
		}

		return preferenceContent;
	}

	@Override
	public String readWeasisPreferences(String user, String profileName, String moduleName) throws SQLException {
		return readWeasisPreferences(user, profileName, moduleName, false);
	}

	/**
	 * Updates Weasis Preferences If no module name is transmitted then we assume that the
	 * request concerns the Weasis Application (module=weasis) If User doesn't exists in
	 * the DB, preferences are inserted in the DB under this new user If Profile doesn't
	 * exists in the DB, If Module doesn't exists in the DB,
	 * @param user User identifier
	 * @param profileName Weasis Profile
	 * @param moduleName Weasis Module
	 * @param preferences
	 * @throws SQLException
	 */
	@Override
	public OperationType updateWeasisPreferences(String user, String profileName, String moduleName, String preferences)
			throws SQLException {
		OperationType operationType;
		moduleName = (moduleName != null) ? moduleName : WEASIS_MODULE_FOR_WEASIS_APPLICATION;

		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("updateWeasisPreferences", user, profileName, moduleName);

		if (!moduleRepository.existsByName(moduleName)) {
			ModuleEntity entity = new ModuleEntity();
			entity.setName(moduleName);
			moduleRepository.save(entity);
		}

		if (!profileRepository.existsByName(profileName)) {
			ProfileEntity profileEntity = new ProfileEntity();
			profileEntity.setName(profileName);
			profileRepository.save(profileEntity);
		}

		if (!preferenceRepository.existsByTargetName(user)) {
			createWeasisPreferences(user, profileName, moduleName, preferences);
			operationType = OperationType.CREATION;
		}
		else {

			// Retrieve Preference By User/Module/Profile names
			PreferenceEntity preference = retrievePreferenceByUserModuleProfileNames(user, moduleName, profileName);
			Long preferencesId = preference != null ? preference.getId() : null;

			if (preferencesId == null) {
				createWeasisPreferences(user, profileName, moduleName, preferences);
				operationType = OperationType.CREATION;
			}
			else {
				preference.setContent(preferences);
				preference.setUpdateDate(LocalDateTime.now());
				preferenceRepository.save(preference);
				operationType = OperationType.UPDATE;
			}
		}

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);

		return operationType;
	}

	public void deleteWeasisPreferences() throws SQLException {
		// TODO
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
		preferenceEntity.setTarget(targetRepository.findOptionalByNameIgnoreCase(user).orElseThrow(SQLException::new));
		preferenceEntity.setProfile(profileRepository.findById(profileId).orElseThrow(SQLException::new));
		preferenceEntity.setModule(moduleRepository.findById(moduleId).orElseThrow(SQLException::new));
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
		// Get the module corresponding to the name requested
		ModuleEntity module = moduleRepository.findByName(moduleName);
		// Get the profile corresponding to the name requested
		ProfileEntity profile = profileRepository.findByName(profileName);
		// Get the target corresponding to the name requested
		TargetEntity target = targetRepository.findByNameIgnoreCase(user);

		Optional<PreferenceEntity> oPreference = Optional.empty();

		if (module != null && profile != null && target != null) {

			// Create the specification to query the preference table
			Specification<PreferenceEntity> preferenceSpecification = new PreferenceByUserProfileModuleSpecification(
					target.getId(), profile.getId(), Collections.singletonList(module.getId()));

			// Apply the specification to retrieve results
			oPreference = preferenceRepository.findOne(Specification.where(preferenceSpecification));
		}

		// Return the entity found
		return oPreference.orElse(null);
	}

}
