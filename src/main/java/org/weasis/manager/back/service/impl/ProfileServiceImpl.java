package org.weasis.manager.back.service.impl;

import java.io.Serializable;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.weasis.manager.back.entity.PreferenceEntity;
import org.weasis.manager.back.model.WeasisProfile;
import org.weasis.manager.back.repository.PreferenceRepository;
import org.weasis.manager.back.repository.ProfileRepository;
import org.weasis.manager.back.service.ProfileService;
import org.weasis.manager.back.util.MDCUtil;

/**
 * CRUD (Create, Read, Update and Delete) methods for Weasis Profiles
 */
@Service
@Transactional
public class ProfileServiceImpl implements ProfileService, Serializable {

	private static final long serialVersionUID = -7924858773898049216L;

	private static final Logger LOGGER = LoggerFactory.getLogger(ProfileServiceImpl.class);

	// Repositories
	private final ProfileRepository profileRepository;

	private final PreferenceRepository preferenceRepository;

	@Autowired
	public ProfileServiceImpl(ProfileRepository profileRepository, PreferenceRepository preferenceRepository) {
		this.profileRepository = profileRepository;
		this.preferenceRepository = preferenceRepository;
	}

	public void createProfile() {
		// TODO
	}

	// READ

	/**
	 * Returns the list of all Weasis Profiles for a User
	 * @param user User
	 * @return the list of all Weasis Profiles for a User
	 * @throws SQLException
	 */
	@Override
	public List<WeasisProfile> readProfiles(String user) throws SQLException {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("readProfiles", user);

		// Get the list of all preferences with the user name in parameter
		List<PreferenceEntity> preferenceEntities = preferenceRepository.findByTargetName(user);

		// Get the distinct list of all profiles from the selected preferences
		List<WeasisProfile> profiles = preferenceEntities.stream()
				.map(preferenceEntity -> new WeasisProfile(preferenceEntity.getProfile().getId(),
						preferenceEntity.getProfile().getName()))
				.distinct().collect(Collectors.toList());

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return profiles;
	}

	/**
	 * Get all profiles from DB and convert them into WeasisProfile object
	 * @return a List of WeasisProfile
	 * @throws SQLException
	 */
	@Override
	public List<WeasisProfile> getAllProfiles() throws SQLException {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("getAllProfiles");
		List<WeasisProfile> allProfiles = profileRepository.findAll().stream()
				.map(p -> new WeasisProfile(p.getId(), p.getName())).collect(Collectors.toList());
		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return allProfiles;
	}

	public void updateProfile() {
		// TODO
	}

	public void deleteProfile() {
		// TODO
	}

}
