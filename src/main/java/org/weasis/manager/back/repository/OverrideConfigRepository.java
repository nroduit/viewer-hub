/*
 *
 *  * Copyright (c) 2022-2024 Weasis Team and other contributors.
 *  *
 *  * This program and the accompanying materials are made available under the terms of the Eclipse
 *  * Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  * License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *  *
 *  * SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.weasis.manager.back.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntityPK;
import org.weasis.manager.back.entity.PackageVersionEntity;

import java.util.List;

/**
 * Repository for the entity OverrideConfig.
 */
@Repository
public interface OverrideConfigRepository extends JpaRepository<OverrideConfigEntity, OverrideConfigEntityPK>,
		JpaSpecificationExecutor<OverrideConfigEntity> {

	/**
	 * Check that the package version (ex: xx.xx.xx-QUALIFIER)/ config (ex:3d) / target
	 * exists in the OverrideConfig repository
	 * @param packageVersionId Package version to evaluate
	 * @param launchConfigId Launch Config to evaluate
	 * @param targetId Target to evaluate
	 * @return true if the override config exists
	 */
	boolean existsByPackageVersionIdAndLaunchConfigIdAndTargetId(Long packageVersionId, Long launchConfigId,
			Long targetId);

	/**
	 * Find by Package Version Id, Launch ConfigId And Target Id
	 * @param packageVersionId Package version Id
	 * @param launchConfigId Launch Config Id
	 * @param targetId Target Id
	 * @return OverrideConfigEntity found
	 */
	OverrideConfigEntity findByPackageVersionIdAndLaunchConfigIdAndTargetId(Long packageVersionId, Long launchConfigId,
			Long targetId);

	/**
	 * Find by Package Version Id, Launch ConfigId And Target name
	 * @param packageVersionId Package version Id
	 * @param launchConfigId Launch Config Id
	 * @param targetName Target Name
	 * @return OverrideConfigEntity found
	 */
	OverrideConfigEntity findByPackageVersionIdAndLaunchConfigIdAndTargetName(Long packageVersionId,
			Long launchConfigId, String targetName);

	/**
	 * Find by Package Version Id
	 * @param packageVersionId Package version Id
	 * @return OverrideConfigEntities found
	 */
	List<OverrideConfigEntity> findByPackageVersionId(Long packageVersionId);

	/**
	 * Delete all OverrideConfig entities by package version
	 * @param packageVersion Package version to evaluate
	 */
	void deleteByPackageVersion(PackageVersionEntity packageVersion);

	/**
	 * Delete all OverrideConfig entities by package version and launch config
	 * @param packageVersion Package version to evaluate
	 * @param launchConfig Launch Config to evaluate
	 */
	void deleteByPackageVersionAndLaunchConfig(PackageVersionEntity packageVersion, LaunchConfigEntity launchConfig);

}
