package org.weasis.manager.back.service.impl;

import java.io.Serializable;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.weasis.manager.back.entity.PreferenceEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.repository.PreferenceRepository;
import org.weasis.manager.back.service.ApplicationPreferenceUserService;
import org.weasis.manager.back.util.MDCUtil;

/**
 * CRUD (Create, Read, Update and Delete) methods for Weasis Users
 */
@Service
@Transactional
public class ApplicationPreferenceUserServiceImpl implements ApplicationPreferenceUserService, Serializable {

	private static final long serialVersionUID = -4189209988419416452L;

	private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationPreferenceUserServiceImpl.class);

	// Repositories
	private final PreferenceRepository preferenceRepository;

	@Autowired
	public ApplicationPreferenceUserServiceImpl(final PreferenceRepository preferenceRepository) {
		this.preferenceRepository = preferenceRepository;
	}

	public void createUser() {
		// TODO
	}

	// READ

	/**
	 * Returns the list of all Weasis Users
	 * @return the list of all Weasis Users
	 */
	@Override
	public List<TargetEntity> readAllUsers() throws SQLException {
		Instant tStart = Instant.now();

		MDCUtil.startDBOperationLogging("readAllUsers");

		// Retrieve the different users from DB
		List<TargetEntity> distinctTargets = preferenceRepository.findAll().stream().map(PreferenceEntity::getTarget)
				.distinct().toList();

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return distinctTargets;
	}

	public void updateUser() {
		// TODO
	}

	public void deleteUser() {
		// TODO
	}

}
