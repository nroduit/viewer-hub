package org.weasis.manager.back.service;

import java.util.Set;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.entity.TargetEntity;

public interface OverrideConfigService {

	OverrideConfigEntity create(OverrideConfigEntity overrideConfig);

	OverrideConfigEntity update(OverrideConfigEntity overrideConfig);

	/**
	 * Retrieve the configuration properties
	 * @param packageVersionId Package version id
	 * @param launchConfigId Launch config id
	 * @param groupId Group id
	 * @return the configuration found
	 */
	OverrideConfigEntity retrieveProperties(Long packageVersionId, Long launchConfigId, Long groupId);

	/**
	 * Check that the package version (ex: xx.xx.xx-QUALIFIER)/ config (ex:3d) / target
	 * exists in the OverrideConfig repository
	 * @param packageVersion Package version to evaluate
	 * @param launchConfig Launch Config to evaluate
	 * @param target Target to evaluate
	 * @return true if the override config exists
	 */
	boolean existOverrideConfigWithVersionConfigTarget(PackageVersionEntity packageVersion,
			LaunchConfigEntity launchConfig, TargetEntity target);

	void saveAll(Set<OverrideConfigEntity> overrideConfigEntities);

	Set<PackageVersionEntity> retrieveDistinctPackageVersionEntities();

	Set<LaunchConfigEntity> retrieveDistinctLaunchConfigEntities();

	Set<TargetEntity> retrieveDistinctGroupEntities();

}
