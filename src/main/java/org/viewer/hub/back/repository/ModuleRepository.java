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
import org.viewer.hub.back.entity.ModuleEntity;

import java.util.List;
import java.util.Optional;

/**
 * Repository for the entity Module.
 */
public interface ModuleRepository extends JpaRepository<ModuleEntity, Long> {

	/**
	 * Retrieve the module corresponding to the name in parameter
	 * @param moduleName module name to look for
	 * @return the module corresponding to the name in parameter
	 */
	ModuleEntity findFirstByName(String moduleName);

	/**
	 * Retrieve the list of modules starting with the name in parameter
	 * @param moduleName module name to look for
	 * @return modules starting with the name in parameter
	 */
	List<ModuleEntity> findByNameStartsWith(String moduleName);

	/**
	 * Retrieve the list of modules not like the name in parameter
	 * @param moduleName module name to look for
	 * @return modules not like the name in parameter
	 */
	List<ModuleEntity> findByNameNotLike(String moduleName);

	/**
	 * Retrieve the module corresponding to the name in parameter
	 * @param moduleName module name
	 * @return the module found
	 */
	ModuleEntity findByName(String moduleName);

	/**
	 * Retrieve the module corresponding to the name in parameter: return an optional
	 * @param moduleName module name
	 * @return optional module found
	 */
	Optional<ModuleEntity> findOptionalByName(String moduleName);

	/**
	 * Retrieve the first module (lowest id) matching the name in parameter, ignoring case
	 * @param moduleName module name
	 * @return optional module found
	 */
	Optional<ModuleEntity> findFirstByNameIgnoreCaseOrderByIdAsc(String moduleName);

	/**
	 * Resolve a module by name, case-insensitive: the exact name is preferred, otherwise
	 * the first module matching the name ignoring case
	 * @param moduleName module name
	 * @return optional module found
	 */
	default Optional<ModuleEntity> resolveByName(String moduleName) {
		return this.findOptionalByName(moduleName).or(() -> this.findFirstByNameIgnoreCaseOrderByIdAsc(moduleName));
	}

	/**
	 * Check if the module corresponding to the name in parameter exists
	 * @param moduleName module name to look for
	 * @return true if the module with the given name exists
	 */
	boolean existsByName(String moduleName);

	/**
	 * Check if a module has the name in parameter (case-insensitive)
	 * @param moduleName module name to look for
	 * @return true if a module with the given name exists, ignoring case
	 */
	boolean existsByNameIgnoreCase(String moduleName);

	/**
	 * Check if another module than the one in parameter has the name in parameter
	 * (case-insensitive)
	 * @param moduleName module name to look for
	 * @param id id of the module to exclude
	 * @return true if another module with the given name exists, ignoring case
	 */
	boolean existsByNameIgnoreCaseAndIdNot(String moduleName, Long id);

}
