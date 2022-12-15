package org.weasis.manager.back.service.impl;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.weasis.manager.back.entity.PreferenceEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.repository.PreferenceRepository;
import org.weasis.manager.back.service.ApplicationPreferenceUserService;

/**
 * CRUD (Create, Read, Update and Delete) methods for Weasis Users
 */
@Service
@Transactional
@Slf4j
public class ApplicationPreferenceUserServiceImpl implements ApplicationPreferenceUserService, Serializable {

	private static final long serialVersionUID = -4189209988419416452L;

	// Repositories
	private final PreferenceRepository preferenceRepository;

	@Autowired
	public ApplicationPreferenceUserServiceImpl(final PreferenceRepository preferenceRepository) {
		this.preferenceRepository = preferenceRepository;
	}

	@Override
	public List<TargetEntity> readAllUsers() {
		log.debug("readAllUsers");
		// Retrieve the different users from DB
		List<TargetEntity> targetEntities = preferenceRepository.findAll().stream().map(PreferenceEntity::getTarget)
				.toList();
		return targetEntities.stream().filter(t -> Objects.equals(t.getType(), TargetType.USER)).distinct().toList();
	}

}
