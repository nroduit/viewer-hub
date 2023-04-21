package org.weasis.manager.back.service;

import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.front.views.override.component.OverrideConfigFilter;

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
	 * Retrieve the configuration properties for default group
	 * @param packageVersionId Package version id
	 * @param launchConfigId Launch config id
	 * @return the configuration found
	 */
	OverrideConfigEntity retrieveDefaultGroupProperties(Long packageVersionId, Long launchConfigId);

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

	/**
	 * Retrieve override configs depending on filter and pageable
	 * @param filter Filter to evaluate
	 * @param pageable Pageable to evaluate
	 * @return Override config entities found
	 */
	Page<OverrideConfigEntity> retrieveOverrideConfigsPageable(OverrideConfigFilter filter, Pageable pageable);

	/**
	 * Count override configs depending on filter
	 * @param filter Filter to evaluate
	 * @return Count of override configs entities found
	 */
	int countOverrideConfigs(OverrideConfigFilter filter);

	boolean doesOverrideConfigAlreadyExists(OverrideConfigEntity overrideConfigEntity);

}
