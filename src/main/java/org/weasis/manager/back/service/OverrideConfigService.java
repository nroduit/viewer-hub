package org.weasis.manager.back.service;

import org.weasis.manager.back.entity.OverrideConfigEntity;

public interface OverrideConfigService {

	OverrideConfigEntity create(OverrideConfigEntity overrideConfig);

	OverrideConfigEntity update(OverrideConfigEntity overrideConfig);

	/**
	 * Check that the package version (ex: xx.xx.xx-QUALIFIER)/ config (ex:3d) / group exists in the OverrideConfig repository
	 * @param packageVersion Package version to evaluate
	 * @param launchConfig Launch Config to evaluate
	 * @param group Group to evaluate
	 * @return true if the override config exists
	 */
//	boolean existOverrideConfigWithVersionConfigGroup(PackageVersionEntity packageVersion, LaunchConfigEntity launchConfig, TargetEntity group);

}
