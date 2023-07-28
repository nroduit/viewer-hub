package org.weasis.manager.front.views.override;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.service.OverrideConfigService;
import org.weasis.manager.back.service.PackageService;
import org.weasis.manager.front.views.override.component.OverrideConfigFilter;
import org.weasis.manager.front.views.override.component.RefreshPackageGridEvent;

import java.io.InputStream;
import java.util.Set;

/**
 * Logic managing override of package configuration
 */
@Service
public class OverrideLogic {

	// View
	private OverrideView overrideView;

	// Service
	private final OverrideConfigService overrideConfigService;

	private final PackageService packageService;

	@Autowired
	public OverrideLogic(final OverrideConfigService overrideConfigService, final PackageService packageService) {
		this.overrideConfigService = overrideConfigService;
		this.packageService = packageService;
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

	/**
	 * Update an OverrideConfigEntity in DB
	 * @param overrideConfigEntity OverrideConfigEntity
	 * @return updated OverrideConfigEntity
	 */
	public OverrideConfigEntity updateOverrideConfig(OverrideConfigEntity overrideConfigEntity) {
		return overrideConfigService.update(overrideConfigEntity);
	}

	/**
	 * Check if an OverrideConfigEntity already exists
	 * @param overrideConfigEntity OverrideConfigEntity
	 * @return true if the OverrideConfigEntity already exists
	 */
	public boolean doesOverrideConfigAlreadyExists(OverrideConfigEntity overrideConfigEntity) {
		return overrideConfigService.doesOverrideConfigAlreadyExists(overrideConfigEntity);
	}

	/**
	 * For the package version/launch config of the entity in parameter, retrieve the
	 * values from default group and set them in the entity in parameter
	 * @param overrideConfig Override config to modify
	 */
	public void copyAllValuesFromDefaultGroupExceptId(OverrideConfigEntity overrideConfig) {
		if (overrideConfig != null && overrideConfig.getPackageVersion() != null
				&& overrideConfig.getPackageVersion().getId() != null && overrideConfig.getLaunchConfig() != null
				&& overrideConfig.getLaunchConfig().getId() != null) {
			overrideConfig.replaceNullPropertiesByDefault(overrideConfigService.retrieveDefaultGroupProperties(
					overrideConfig.getPackageVersion().getId(), overrideConfig.getLaunchConfig().getId()));
		}
	}

	/**
	 * Delete package version selected
	 * @param overrideConfigEntity OverrideConfigEntity to delete in the volume
	 */
	public void deleteVersion(OverrideConfigEntity overrideConfigEntity) {
		// Delete resource in volume
		packageService.deleteResourcePackageVersion(overrideConfigEntity);
	}

	/**
	 * Manage the upload of the package version to add
	 * @param fileData InputStream corresponding to the zip file to extract
	 * @param versionToUpload Version to upload
	 */
	public void handlePackageVersionToUpload(InputStream fileData, String versionToUpload) {
		packageService.handlePackageVersionToUpload(fileData, versionToUpload);
	}

	/**
	 * Manage the upload of the i18n version to add
	 * @param fileData InputStream corresponding to the zip file to extract
	 * @param fileName File name
	 */
	public void handleI18nVersionToUpload(InputStream fileData, String fileName) {
		packageService.handleI18nVersionToUpload(fileData, fileName);
	}

	@Async
	@EventListener
	public void onRefreshPackageGridEvent(RefreshPackageGridEvent refreshPackageGridEvent) {
		overrideView.clearUploadedFileAndRefresh();
	}

}
