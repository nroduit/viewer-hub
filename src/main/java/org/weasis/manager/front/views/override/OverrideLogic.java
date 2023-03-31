package org.weasis.manager.front.views.override;

import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.service.OverrideConfigService;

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

}
