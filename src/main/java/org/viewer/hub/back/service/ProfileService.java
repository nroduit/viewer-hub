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

package org.viewer.hub.back.service;

import org.viewer.hub.back.model.WeasisProfile;

import java.sql.SQLException;
import java.util.List;

public interface ProfileService {

	/**
	 * Returns the list of all Weasis Profiles for a User
	 * @param user User
	 * @return the list of all Weasis Profiles for a User
	 * @throws SQLException
	 */
	List<WeasisProfile> readProfiles(String user) throws SQLException;

	/**
	 * Get all profiles from DB and convert them into WeasisProfile object
	 * @return a List of WeasisProfile
	 * @throws SQLException
	 */
	List<WeasisProfile> retrieveAllProfiles() throws SQLException;

	/**
	 * Create a new profile
	 * @param name Profile name
	 * @return the profile created
	 * @throws IllegalArgumentException if the name is invalid or already used
	 */
	WeasisProfile createProfile(String name);

	/**
	 * Rename an existing profile
	 * @param id Profile id
	 * @param name New profile name
	 * @return the profile updated
	 * @throws IllegalArgumentException if the profile does not exist or the name is
	 * invalid or already used
	 */
	WeasisProfile updateProfile(Long id, String name);

	/**
	 * Delete a profile not used by any preference
	 * @param id Profile id
	 * @throws IllegalStateException if the profile is used by preferences
	 */
	void deleteProfile(Long id);

	/**
	 * Count the preferences using the profile
	 * @param id Profile id
	 * @return number of preferences using the profile
	 */
	long countPreferences(Long id);

	/**
	 * Check if a profile other than the one in parameter already has this name
	 * @param name Profile name
	 * @param excludedId Id of the profile to exclude (null when creating)
	 * @return true if the name is already used
	 */
	boolean isNameAlreadyUsed(String name, Long excludedId);

}
