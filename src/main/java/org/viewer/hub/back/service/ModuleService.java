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

import org.viewer.hub.back.model.WeasisModule;

import java.sql.SQLException;
import java.util.List;

public interface ModuleService {

	/**
	 * Returns the list of all Weasis Modules found for a User and a Weasis Profile (name)
	 * @param user User
	 * @param profileName Profile Name
	 * @return the list of all Weasis Modules found for a User and a Weasis Profile
	 * @throws SQLException
	 */
	List<WeasisModule> readWeasisModules(String user, String profileName) throws SQLException;

	/**
	 * Get all modules from DB and convert them into WeasisModule object
	 * @return a List of WeasisModule
	 */
	List<WeasisModule> retrieveAllModules();

	/**
	 * Create a new module
	 * @param name Module name
	 * @return the module created
	 * @throws IllegalArgumentException if the name is invalid or already used
	 */
	WeasisModule createModule(String name);

	/**
	 * Rename an existing module
	 * @param id Module id
	 * @param name New module name
	 * @return the module updated
	 * @throws IllegalArgumentException if the module does not exist or the name is
	 * invalid or already used
	 */
	WeasisModule updateModule(Long id, String name);

	/**
	 * Delete a module not used by any preference
	 * @param id Module id
	 * @throws IllegalStateException if the module is used by preferences
	 */
	void deleteModule(Long id);

	/**
	 * Count the preferences using the module
	 * @param id Module id
	 * @return number of preferences using the module
	 */
	long countPreferences(Long id);

	/**
	 * Check if a module other than the one in parameter already has this name
	 * @param name Module name
	 * @param excludedId Id of the module to exclude (null when creating)
	 * @return true if the name is already used
	 */
	boolean isNameAlreadyUsed(String name, Long excludedId);

}
