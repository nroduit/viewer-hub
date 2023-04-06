package org.weasis.manager.front.views.override;

import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.service.OverrideConfigService;
import org.weasis.manager.front.views.override.component.OverrideConfigFilter;

/**
 * Logic managing override of package configuration
 */
@Service
public class OverrideLogic {

	// View
	private OverrideView overrideView;

	// Service
	private final OverrideConfigService overrideConfigService;

	@Autowired
	public OverrideLogic(final OverrideConfigService overrideConfigService) {
		this.overrideConfigService = overrideConfigService;
		this.overrideView = null;
	}

	public OverrideView getOverrideView() {
		return overrideView;
	}

	public void setOverrideView(OverrideView overrideView) {
		this.overrideView = overrideView;
	}

	public Set<PackageVersionEntity> retrievePackageVersions() {
		return overrideConfigService.retrieveDistinctPackageVersionEntities();
	}

	public Set<LaunchConfigEntity> retrieveLaunchConfigs() {
		return overrideConfigService.retrieveDistinctLaunchConfigEntities();
	}

	public Set<TargetEntity> retrieveGroups() {
		return overrideConfigService.retrieveDistinctGroupEntities();
	}

// TODO: to remove ?
	public OverrideConfigEntity retrieveSelectedOverrideConfigEntity(PackageVersionEntity packageVersionEntity,
			LaunchConfigEntity launchConfigEntity, TargetEntity group) {
		return packageVersionEntity != null && launchConfigEntity != null && group != null ? overrideConfigService
			.retrieveProperties(packageVersionEntity.getId(), launchConfigEntity.getId(), group.getId()) : null;
	}

	/**
	 * Retrieve Override Configs
	 * @param filter Filter to apply
	 * @param pageable Pageable
	 * @return Page of Override Configs
	 */
	public Page<OverrideConfigEntity> retrieveOverrideConfigs(OverrideConfigFilter filter, Pageable pageable) {
		return overrideConfigService.retrieveOverrideConfigsPageable(filter, pageable);
	}

	/**
	 * Count number of Override Configs
	 * @param filter Filter to apply
	 * @return number of Override Configs
	 */
	public int countOverrideConfigs(OverrideConfigFilter filter) {
		return overrideConfigService.countOverrideConfigs(filter);
	}

	public OverrideConfigEntity updateOverrideConfig(OverrideConfigEntity overrideConfigEntity) {
		return overrideConfigService.update(overrideConfigEntity);
	}

	public boolean doesOverrideConfigAlreadyExists(OverrideConfigEntity overrideConfigEntity) {
		return overrideConfigService.doesOverrideConfigAlreadyExists(overrideConfigEntity);
	}

}
