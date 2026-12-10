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

package org.viewer.hub.back.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.viewer.hub.back.entity.ProfileEntity;

import java.util.Optional;

/**
 * Repository for the entity Profile.
 */
public interface ProfileRepository extends JpaRepository<ProfileEntity, Long> {

	/**
	 * Retrieve the profile corresponding to the name in parameter
	 * @param profileName profile name
	 * @return the profile found
	 */
	ProfileEntity findByName(String profileName);

	/**
	 * Retrieve the profile corresponding to the name in parameter: return an optional
	 * @param profileName profile name
	 * @return optional profile found
	 */
	Optional<ProfileEntity> findOptionalByName(String profileName);

	/**
	 * Retrieve the first profile (lowest id) matching the name in parameter, ignoring
	 * case
	 * @param profileName profile name
	 * @return optional profile found
	 */
	Optional<ProfileEntity> findFirstByNameIgnoreCaseOrderByIdAsc(String profileName);

	/**
	 * Resolve a profile by name, case-insensitive: the exact name is preferred, otherwise
	 * the first profile matching the name ignoring case
	 * @param profileName profile name
	 * @return optional profile found
	 */
	default Optional<ProfileEntity> resolveByName(String profileName) {
		return this.findOptionalByName(profileName).or(() -> this.findFirstByNameIgnoreCaseOrderByIdAsc(profileName));
	}

	/**
	 * Check if the profile corresponding to the name in parameter exists
	 * @param profileName profile name to look for
	 * @return true if the profile with the given name exists
	 */
	boolean existsByName(String profileName);

	/**
	 * Check if a profile has the name in parameter (case-insensitive)
	 * @param profileName profile name to look for
	 * @return true if a profile with the given name exists, ignoring case
	 */
	boolean existsByNameIgnoreCase(String profileName);

	/**
	 * Check if another profile than the one in parameter has the name in parameter
	 * (case-insensitive)
	 * @param profileName profile name to look for
	 * @param id id of the profile to exclude
	 * @return true if another profile with the given name exists, ignoring case
	 */
	boolean existsByNameIgnoreCaseAndIdNot(String profileName, Long id);

}
