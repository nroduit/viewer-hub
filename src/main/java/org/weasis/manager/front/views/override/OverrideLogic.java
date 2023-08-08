package org.weasis.manager.front.views.override;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.controller.exception.TechnicalException;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.model.Message;
import org.weasis.manager.back.model.MessageFormat;
import org.weasis.manager.back.model.MessageLevel;
import org.weasis.manager.back.model.MessageType;
import org.weasis.manager.back.service.OverrideConfigService;
import org.weasis.manager.back.service.PackageService;
import org.weasis.manager.front.views.override.component.OverrideConfigFilter;
import org.weasis.manager.front.views.override.component.PackageVersionFileUpload;
import org.weasis.manager.front.views.override.component.RefreshPackageGridEvent;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

/**
 * Logic managing override of package configuration
 */
@Getter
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
	public void handleUploadI18n(InputStream fileData, String fileName) {
		packageService.handleI18nVersionToUpload(fileData, fileName);
	}

	@Async
	@EventListener
	public void onRefreshPackageGridEvent(RefreshPackageGridEvent refreshPackageGridEvent) {
		overrideView.clearUploadedFileAndRefresh();
	}

	/**
	 * Handle upload of weasis-native package version
	 */
	public void handleUploadWeasisNative(PackageVersionFileUpload packageVersionFileUpload) {
		try (InputStream fileDataInputStream = packageVersionFileUpload.getMemoryBuffer().getInputStream()) {

			// Determine the version to upload, if incorrect format return null
			String versionToUpload = checkVersionToUpload(fileDataInputStream);

			// Reset the input stream in order to start again the browsing of the zip file
			// to import
			resetInputStream(fileDataInputStream);

			if (versionToUpload != null) {
				handlePackageVersionToUpload(fileDataInputStream, versionToUpload);
			}
			else {
				overrideView.getPackageVersionUpload().getPackageVersionFileUpload().clearFileList();
				overrideView.displayMessage(new Message(MessageLevel.ERROR, MessageFormat.TEXT,
						"Issue when importing: rebuild before importing your weasis-native zip file with appropriate version in the property weasis.version of the file config.properties "),
						MessageType.NOTIFICATION_MESSAGE);
			}
		}
		catch (IOException e) {
			throw new TechnicalException(
					"Issue when getting the input stream of the upload component:%s".formatted(e.getMessage()));
		}
	}

	/**
	 * Reset the input stream in order to start again the browsing of the stream
	 * @param inputStream To reset
	 */
	private static void resetInputStream(InputStream inputStream) {
		try {
			inputStream.reset();
		}
		catch (IOException e) {
			throw new TechnicalException("Issue during reset of the inputStream:%s".formatted(e.getMessage()));
		}
	}

	/**
	 * Determine the version to upload, if incorrect format return null.
	 * @param fileData To evaluate
	 * @return null if incorrect format of the version, otherwise return the version to
	 * upload
	 */
	public String checkVersionToUpload(InputStream fileData) {
		return packageService.checkWeasisNativeVersionToUpload(fileData);
	}

}
