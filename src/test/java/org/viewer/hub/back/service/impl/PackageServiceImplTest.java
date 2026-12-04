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

package org.viewer.hub.back.service.impl;

import jakarta.validation.constraints.NotNull;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.ResourceUtils;
import org.viewer.hub.back.config.properties.EnvironmentOverrideProperties;
import org.viewer.hub.back.constant.PropertiesFileName;
import org.viewer.hub.back.entity.LaunchConfigEntity;
import org.viewer.hub.back.entity.OverrideConfigEntity;
import org.viewer.hub.back.entity.PackageVersionEntity;
import org.viewer.hub.back.entity.TargetEntity;
import org.viewer.hub.back.entity.WeasisPropertyEntity;
import org.viewer.hub.back.enums.LaunchConfigType;
import org.viewer.hub.back.enums.TargetType;
import org.viewer.hub.back.model.version.MinimalReleaseVersion;
import org.viewer.hub.back.repository.LaunchConfigRepository;
import org.viewer.hub.back.repository.PackageVersionRepository;
import org.viewer.hub.back.security.PackageSignatureVerifier;
import org.viewer.hub.back.service.CacheService;
import org.viewer.hub.back.service.OverrideConfigService;
import org.viewer.hub.back.service.S3Service;
import org.viewer.hub.back.service.TargetService;
import org.viewer.hub.back.util.PackageUtil;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.viewer.hub.back.util.PackageEvaluator;
import org.viewer.hub.back.util.VersionFacts;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;

@ExtendWith(MockitoExtension.class)
class PackageServiceImplTest {

	@Mock
	private CacheService cacheService;

	@Mock
	private OverrideConfigService overrideConfigService;

	@Mock
	private TargetService targetService;

	@Mock
	private PackageVersionRepository packageVersionRepository;

	@Mock
	private LaunchConfigRepository launchConfigRepository;

	@Mock
	private S3Service s3Service;

	@Mock
	private ApplicationEventPublisher applicationEventPublisher;

	@Mock
	private EnvironmentOverrideProperties environmentOverrideProperties;

	@Mock
	private PackageSignatureVerifier packageSignatureVerifier;

	@Spy
	private PackageVersionRefresher packageVersionRefresher = new PackageVersionRefresher();

	@InjectMocks
	private PackageServiceImpl packageService;

	@NotNull
	private static Set<String> buildAvailableWeasisPackageVersions() {
		return Set.of("4.0.3-TEST", "3.8.2-MGR", "4.0.2-TEST", "4.0.2-MGR", "3.8.2-TEST", "4.0.1", "4.1.0-MGR", "4.5.0",
				"4.5.0.1-MGR", "4.5.0.2-TEST");
	}

	@NotNull
	private static List<MinimalReleaseVersion> buildMinimalReleaseVersions() {
		return List.of(new MinimalReleaseVersion("3.6.0", "3.6.0", "2.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("3.6.1", "3.6.0", "2.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("3.6.2", "3.6.0", "2.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("3.7.0", "3.7.0", "3.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("3.7.1", "3.7.0", "3.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("3.8.0", "3.7.0", "3.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("3.8.1", "3.7.0", "3.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("3.8.2", "3.7.0", "3.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("4.0.0", "4.0.0", "3.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("4.0.1", "4.0.0", "3.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("4.0.2", "4.0.0", "3.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("4.0.3", "4.0.0", "3.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("4.1.0", "4.1.0", "4.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("4.5.0", "4.5.0", "4.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("4.5.0.1", "4.5.0", "4.0.0-SNAPSHOT"),
				new MinimalReleaseVersion("4.5.0.2", "4.5.0", "4.0.0-SNAPSHOT"));
	}

	@NotNull
	private static Map<String, String> buildAvailablePackageVersionMappingToCompare() {
		Map<String, String> toCompare = new HashMap<>();
		toCompare.put("3.8.2-MGR", "3.8.2-MGR");
		toCompare.put("4.0.2-TEST", "4.0.3-TEST");
		toCompare.put("4.0.0-MGR", "4.0.2-MGR");
		toCompare.put("4.0.1-MGR", "4.0.2-MGR");
		toCompare.put("4.5.0.2-MGR", "4.5.0.1-MGR");
		toCompare.put("3.6.1-TEST", null);
		toCompare.put("3.7.1-TEST", "3.8.2-TEST");
		toCompare.put("3.7.0-MGR", "3.8.2-MGR");
		toCompare.put("3.6.0-NO_QUALIFIER", null);
		toCompare.put("4.5.0-NO_QUALIFIER", "4.5.0");
		toCompare.put("4.0.2-NO_QUALIFIER", "4.0.1");
		toCompare.put("4.0.3-NO_QUALIFIER", "4.0.1");
		toCompare.put("4.0.0-TEST", "4.0.3-TEST");
		toCompare.put("3.6.2-NO_QUALIFIER", null);
		toCompare.put("4.0.3-TEST", "4.0.3-TEST");
		toCompare.put("3.6.1-NO_QUALIFIER", null);
		toCompare.put("3.7.1-MGR", "3.8.2-MGR");
		toCompare.put("3.7.0-NO_QUALIFIER", null);
		toCompare.put("4.5.0.2-NO_QUALIFIER", "4.5.0");
		toCompare.put("4.5.0.1-NO_QUALIFIER", "4.5.0");
		toCompare.put("4.0.2-MGR", "4.0.2-MGR");
		toCompare.put("3.6.2-TEST", null);
		toCompare.put("3.8.2-TEST", "3.8.2-TEST");
		toCompare.put("4.1.0-TEST", null);
		toCompare.put("4.5.0-TEST", "4.5.0.2-TEST");
		toCompare.put("4.1.0-MGR", "4.1.0-MGR");
		toCompare.put("3.8.0-MGR", "3.8.2-MGR");
		toCompare.put("4.0.3-MGR", "4.0.2-MGR");
		toCompare.put("3.6.1-MGR", null);
		toCompare.put("3.7.1-NO_QUALIFIER", null);
		toCompare.put("4.5.0.2-TEST", "4.5.0.2-TEST");
		toCompare.put("3.8.1-NO_QUALIFIER", null);
		toCompare.put("4.1.0-NO_QUALIFIER", null);
		toCompare.put("4.0.1-TEST", "4.0.3-TEST");
		toCompare.put("3.6.0-MGR", null);
		toCompare.put("3.8.0-NO_QUALIFIER", null);
		toCompare.put("3.6.2-MGR", null);
		toCompare.put("3.8.1-MGR", "3.8.2-MGR");
		toCompare.put("3.8.1-TEST", "3.8.2-TEST");
		toCompare.put("4.5.0.1-MGR", "4.5.0.1-MGR");
		toCompare.put("4.0.1-NO_QUALIFIER", "4.0.1");
		toCompare.put("4.5.0-MGR", "4.5.0.1-MGR");
		toCompare.put("3.8.2-NO_QUALIFIER", null);
		toCompare.put("4.0.0-NO_QUALIFIER", "4.0.1");
		toCompare.put("3.6.0-TEST", null);
		toCompare.put("3.7.0-TEST", "3.8.2-TEST");
		toCompare.put("3.8.0-TEST", "3.8.2-TEST");
		toCompare.put("4.5.0.1-TEST", "4.5.0.2-TEST");
		return toCompare;
	}

	@Test
	void when_checkingVersionAlreadyExists_withQualifierNotInstalled_should_returnFalse() {
		Mockito.when(this.packageVersionRepository.findByVersionNumberAndQualifier("1.0.0", "-MGR"))
			.thenReturn(Optional.empty());

		AssertionsForClassTypes.assertThat(this.packageService.doesVersionNumberAlreadyExists("1.0.0-MGR")).isFalse();
		Mockito.verify(this.packageVersionRepository, Mockito.never()).findByVersionNumber(any());
	}

	@Test
	void when_checkingVersionAlreadyExists_withQualifierInstalled_should_returnTrue() {
		Mockito.when(this.packageVersionRepository.findByVersionNumberAndQualifier("1.0.0", "-TEST"))
			.thenReturn(Optional.of(new PackageVersionEntity()));

		AssertionsForClassTypes.assertThat(this.packageService.doesVersionNumberAlreadyExists("1.0.0-TEST")).isTrue();
	}

	@Test
	void when_checkingVersionAlreadyExists_withoutQualifier_should_searchWithNullQualifier() {
		Mockito.when(this.packageVersionRepository.findByVersionNumberAndQualifier("1.0.0", null))
			.thenReturn(Optional.of(new PackageVersionEntity()));

		AssertionsForClassTypes.assertThat(this.packageService.doesVersionNumberAlreadyExists("1.0.0")).isTrue();
	}

	@Test
	void when_checkingVersionAlreadyExists_withNullOrBlankVersion_should_returnFalse() {
		AssertionsForClassTypes.assertThat(this.packageService.doesVersionNumberAlreadyExists(null)).isFalse();
		AssertionsForClassTypes.assertThat(this.packageService.doesVersionNumberAlreadyExists(" ")).isFalse();
		Mockito.verifyNoInteractions(this.packageVersionRepository);
	}

	@Test
	void when_retrievingPackageVersionByVersionNumber_withQualifier_should_returnOnlyExactVersion() {
		PackageVersionEntity entity = new PackageVersionEntity();
		Mockito.when(this.packageVersionRepository.findByVersionNumberAndQualifier("1.0.0", "-TEST"))
			.thenReturn(Optional.of(entity));
		Mockito.when(this.packageVersionRepository.findByVersionNumberAndQualifier("1.0.0", "-MGR"))
			.thenReturn(Optional.empty());

		assertThat(this.packageService.retrievePackageVersionByVersionNumber("1.0.0-TEST")).containsExactly(entity);
		assertThat(this.packageService.retrievePackageVersionByVersionNumber("1.0.0-MGR")).isEmpty();
	}

	@Test
	void when_retrievingPackageVersionByVersionNumber_withNullVersion_should_returnEmptyList() {
		assertThat(this.packageService.retrievePackageVersionByVersionNumber(null)).isEmpty();
	}

	@Test
	void when_retrieveAvailableWeasisPackageVersions_should_retrieveFolderNamesInWeasisPackage()
			throws IOException, URISyntaxException {
		// Call method
		Set<String> availableWeasisPackageVersions = this.packageService
			.retrieveAvailableWeasisPackageVersions(Files.list(Paths.get(
					Objects.requireNonNull(Thread.currentThread().getContextClassLoader().getResource("weasis/package"))
						.toURI())));

		// Test results
		AssertionsForClassTypes.assertThat(availableWeasisPackageVersions.size()).isEqualTo(10);
		AssertionsForClassTypes
			.assertThat(availableWeasisPackageVersions.containsAll(buildAvailableWeasisPackageVersions()))
			.isTrue();
	}

	@Test
	void when_retrievingMinimalVersions_should_deserializeFileContainingVersionsMapping() throws IOException {
		// Mock
		Mockito.when(this.s3Service.retrieveS3Object(any()))
			.thenReturn(new FileInputStream(ResourceUtils.getFile("classpath:weasis/mapping-minimal-version.json")));

		// Call method
		List<MinimalReleaseVersion> minimalReleaseVersions = this.packageService
			.retrieveS3MinimalReleaseVersions("key");

		// Test results
		MinimalReleaseVersion minimalReleaseVersionExample = new MinimalReleaseVersion();
		minimalReleaseVersionExample.setReleaseVersion("4.0.3");
		minimalReleaseVersionExample.setMinimalVersion("4.0.0");
		minimalReleaseVersionExample.setI18nVersion("3.0.0-SNAPSHOT");
		AssertionsForClassTypes.assertThat(minimalReleaseVersions.size()).isEqualTo(16);
		AssertionsForClassTypes.assertThat(minimalReleaseVersions.contains(minimalReleaseVersionExample)).isTrue();
	}

	@Test
	void when_determiningAvailablePackageVersionMapping_should_mapCoherentVersions() {

		// init data
		Set<String> availableWeasisPackageVersions = buildAvailableWeasisPackageVersions();
		List<MinimalReleaseVersion> minimalReleaseVersions = buildMinimalReleaseVersions();

		// To compare
		Map<String, String> toCompare = buildAvailablePackageVersionMappingToCompare();

		// Call method
		Map<String, String> availablePackageVersionMapping = this.packageService
			.determineAvailablePackageVersionMapping(availableWeasisPackageVersions, minimalReleaseVersions);

		// Test results
		AssertionsForClassTypes.assertThat(availablePackageVersionMapping.size()).isEqualTo(48);
		AssertionsForClassTypes.assertThat(availablePackageVersionMapping.equals(toCompare)).isTrue();
	}

	@Test
	void when_refreshingAvailablePackageVersion_should_runItThroughTheCircuitBreakerRefresher() {
		Mockito.when(this.s3Service.doesS3KeyExists(any())).thenReturn(false);

		this.packageService.refreshAvailablePackageVersion();

		Mockito.verify(this.packageVersionRefresher).refresh(any());
		Mockito.verify(this.s3Service).doesS3KeyExists(any());
		AssertionsForClassTypes.assertThat(this.packageVersionRefresher.isPending()).isFalse();
	}

	@Test
	void when_refreshingAvailablePackageVersionMapping_should_updateDbAndCache() throws FileNotFoundException {
		// Mock
		Mockito.when(this.s3Service.doesS3KeyExists(any())).thenReturn(true);
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisPackagePath",
				"resources/packages/weasis/package");
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisMappingMinimalVersionPath",
				"resources/packages/weasis/mapping-minimal-version.json");
		Mockito.when(this.s3Service.retrieveS3KeysFromPrefix(any()))
			.thenReturn(Set.of("resources/packages/weasis/package/4.1.0-QUALIFIER/test"));
		// Fresh stream per call: the refresh now reads the <version>/current build
		// pointer in
		// addition to the mapping-minimal-version.json, so a single (soon-closed) stream
		// would be
		// consumed twice.
		Mockito.when(this.s3Service.retrieveS3Object(any()))
			.thenAnswer(invocation -> new FileInputStream(
					ResourceUtils.getFile("classpath:weasis/mapping-minimal-version.json")));
		// Package version present in db: the configuration properties are already
		// loaded for the build currently published
		Mockito.when(this.packageVersionRepository.findByVersionNumberAndQualifier(any(), any()))
			.thenReturn(Optional.of(new PackageVersionEntity()));
		Mockito
			.when(this.overrideConfigService.existOverrideConfigWithVersionConfigTargetAndBuildId(any(), any(), any(),
					any()))
			.thenReturn(true);

		// Call method
		this.packageService.refreshAvailablePackageVersion();

		// Test results
		Mockito.verify(this.packageVersionRepository, Mockito.atLeastOnce()).saveAll(any());
		Mockito.verify(this.overrideConfigService, Mockito.atLeastOnce()).saveAll(anySet());
		Mockito.verify(this.cacheService, Mockito.atLeastOnce()).removeAllPackageVersion();
		Mockito.verify(this.cacheService, Mockito.atLeast(1)).putPackageVersion(any(), any());
		Mockito.verify(this.cacheService)
			.putPackageVersion(Mockito.eq(PackageServiceImpl.INSTALLED_PACKAGE_CACHE_KEY_PREFIX + "4.1.0-QUALIFIER"),
					any());
	}

	@Test
	void when_refreshingVersionAlreadyInDbUploadedWithNewBuildId_should_reloadPropertiesFromNewBuildFolder()
			throws FileNotFoundException {
		// Init data
		String version = "4.1.0-MGR";
		String previousBuildId = "previous-build-id";
		String newBuildId = "new-build-id";
		String packagePath = "resources/packages/weasis/package";
		String mappingMinimalVersionPath = "resources/packages/weasis/mapping-minimal-version.json";
		String currentBuildPointerKey = "%s/%s/%s".formatted(packagePath, version,
				PackageUtil.CURRENT_BUILD_POINTER_FILE);
		// Configuration files of the new build: <version>/<buildId>/conf
		String newBuildConfigFolderKey = "%s/%s/%s/conf".formatted(packagePath, version, newBuildId);
		String newBuildDefaultConfigKey = "%s/%s".formatted(newBuildConfigFolderKey,
				PropertiesFileName.CONFIG_PROPERTIES_FILENAME);

		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisPackagePath", packagePath);
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisMappingMinimalVersionPath",
				mappingMinimalVersionPath);

		// Version already in db: its properties have been loaded from the previous build
		PackageVersionEntity packageVersionInDb = new PackageVersionEntity();
		packageVersionInDb.setId(1L);
		packageVersionInDb.setVersionNumber("4.1.0");
		packageVersionInDb.setQualifier("-MGR");
		packageVersionInDb.setBuildId(previousBuildId);

		LaunchConfigEntity defaultLaunchConfig = new LaunchConfigEntity();
		defaultLaunchConfig.setId(2L);
		defaultLaunchConfig.setName(LaunchConfigType.DEFAULT.getCode());
		TargetEntity defaultTarget = new TargetEntity();
		defaultTarget.setId(3L);
		defaultTarget.setName(TargetType.DEFAULT.getCode());
		defaultTarget.setType(TargetType.DEFAULT);

		// Mock
		Mockito.when(this.packageVersionRepository.findAll()).thenReturn(List.of(packageVersionInDb));
		Mockito.when(this.packageVersionRepository.findByVersionNumberAndQualifier("4.1.0", "-MGR"))
			.thenReturn(Optional.of(packageVersionInDb));
		Mockito.when(this.launchConfigRepository.findOptionalByNameIgnoreCase(LaunchConfigType.DEFAULT.getCode()))
			.thenReturn(Optional.of(defaultLaunchConfig));
		Mockito.when(this.targetService.retrieveTargetByName(TargetType.DEFAULT.getCode())).thenReturn(defaultTarget);

		Mockito.when(this.s3Service.doesS3KeyExists(any())).thenReturn(true);
		Mockito.when(this.s3Service.retrieveS3KeysFromPrefix(any())).thenAnswer(invocation -> {
			String prefix = invocation.getArgument(0);
			// Listing of the available versions / listing of the config folder
			return Objects.equals(prefix, packagePath) ? Set.of("%s/%s/file".formatted(packagePath, version))
					: Set.of(newBuildDefaultConfigKey);
		});
		// Fresh stream per call: <version>/current pointer, mapping-minimal-version.json
		// and configuration files are all read from S3
		Mockito.when(this.s3Service.retrieveS3Object(any())).thenAnswer(invocation -> {
			String key = invocation.getArgument(0);
			if (Objects.equals(key, currentBuildPointerKey)) {
				return new ByteArrayInputStream(newBuildId.getBytes(StandardCharsets.UTF_8));
			}
			if (Objects.equals(key, mappingMinimalVersionPath)) {
				return new FileInputStream(ResourceUtils.getFile("classpath:weasis/mapping-minimal-version.json"));
			}
			return new ByteArrayInputStream("weasis.name=Weasis new build".getBytes(StandardCharsets.UTF_8));
		});
		// The configuration in db has been generated from the previous build
		Mockito
			.when(this.overrideConfigService.existOverrideConfigWithVersionConfigTargetAndBuildId(any(), any(), any(),
					any()))
			.thenReturn(false);

		// Call method
		this.packageService.refreshAvailablePackageVersion();

		// Test results: the version in db is pinned on the new build
		AssertionsForClassTypes.assertThat(packageVersionInDb.getBuildId()).isEqualTo(newBuildId);

		// The existence check takes the new build id into account
		Mockito.verify(this.overrideConfigService, Mockito.atLeastOnce())
			.existOverrideConfigWithVersionConfigTargetAndBuildId(Mockito.eq(packageVersionInDb),
					Mockito.eq(defaultLaunchConfig), Mockito.eq(defaultTarget), Mockito.eq(newBuildId));

		// The properties are extracted again from the folder of the new build and saved
		@SuppressWarnings("unchecked")
		ArgumentCaptor<Set<OverrideConfigEntity>> captor = ArgumentCaptor.forClass(Set.class);
		Mockito.verify(this.overrideConfigService, Mockito.atLeastOnce()).saveAll(captor.capture());
		Set<OverrideConfigEntity> savedOverrideConfigs = captor.getValue();

		AssertionsForClassTypes.assertThat(savedOverrideConfigs.size()).isEqualTo(1);
		OverrideConfigEntity savedOverrideConfig = savedOverrideConfigs.iterator().next();
		AssertionsForClassTypes.assertThat(savedOverrideConfig.getBuildId()).isEqualTo(newBuildId);
		AssertionsForClassTypes.assertThat(savedOverrideConfig.getPackageVersion()).isEqualTo(packageVersionInDb);
		AssertionsForClassTypes.assertThat(savedOverrideConfig.getLaunchConfig()).isEqualTo(defaultLaunchConfig);
		AssertionsForClassTypes.assertThat(savedOverrideConfig.getTarget()).isEqualTo(defaultTarget);
		AssertionsForClassTypes.assertThat(savedOverrideConfig.getWeasisPropertyEntities().size()).isEqualTo(1);
		AssertionsForClassTypes.assertThat(savedOverrideConfig.getWeasisPropertyEntities().get(0).getCode())
			.isEqualTo("weasis.name");
		AssertionsForClassTypes.assertThat(savedOverrideConfig.getWeasisPropertyEntities().get(0).getValue())
			.isEqualTo("Weasis new build");
	}

	@NotNull
	private OverrideConfigEntity buildOverrideConfigToDelete(String buildId, String launchConfigName,
			TargetType targetType) {
		PackageVersionEntity packageVersionEntity = new PackageVersionEntity();
		packageVersionEntity.setId(1L);
		packageVersionEntity.setVersionNumber("4.5.0");
		packageVersionEntity.setQualifier("-TEST");
		packageVersionEntity.setBuildId(buildId);
		LaunchConfigEntity launchConfigEntity = new LaunchConfigEntity();
		launchConfigEntity.setId(2L);
		launchConfigEntity.setName(launchConfigName);
		TargetEntity targetEntity = new TargetEntity();
		targetEntity.setId(3L);
		targetEntity.setType(targetType);

		OverrideConfigEntity overrideConfigEntity = new OverrideConfigEntity();
		overrideConfigEntity.setPackageVersion(packageVersionEntity);
		overrideConfigEntity.setLaunchConfig(launchConfigEntity);
		overrideConfigEntity.setTarget(targetEntity);
		return overrideConfigEntity;
	}

	@Test
	void when_deletingConfigOfVersionWithBuildId_should_deleteConfigFileInBuildStampedFolder() {
		// Init data: delete the config 3d of a version published with a build id
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisPackagePath",
				"resources/packages/weasis/package");
		OverrideConfigEntity overrideConfigEntity = this.buildOverrideConfigToDelete("build-42", "3d",
				TargetType.DEFAULT);

		// Mock
		Mockito.when(this.s3Service.deleteS3Objects(any())).thenReturn(CompletableFuture.completedFuture(null));

		// Call method
		this.packageService.deleteResourcePackageVersion(overrideConfigEntity);

		// Test results: the config file is deleted in the folder of the build currently
		// published
		ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
		Mockito.verify(this.s3Service, Mockito.times(1)).deleteS3Objects(captor.capture());
		AssertionsForClassTypes.assertThat(captor.getValue())
			.isEqualTo("resources/packages/weasis/package/4.5.0-TEST/build-42/conf/3d.json");
	}

	@Test
	void when_deletingConfigOfLegacyVersionWithoutBuildId_should_deleteConfigFileAtTopLevel() {
		// Init data: legacy version, its files are still at the top level of the version
		// folder
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisPackagePath",
				"resources/packages/weasis/package");
		OverrideConfigEntity overrideConfigEntity = this.buildOverrideConfigToDelete(null, "3d", TargetType.DEFAULT);

		// Mock
		Mockito.when(this.s3Service.deleteS3Objects(any())).thenReturn(CompletableFuture.completedFuture(null));

		// Call method
		this.packageService.deleteResourcePackageVersion(overrideConfigEntity);

		// Test results
		ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
		Mockito.verify(this.s3Service, Mockito.times(1)).deleteS3Objects(captor.capture());
		AssertionsForClassTypes.assertThat(captor.getValue())
			.isEqualTo("resources/packages/weasis/package/4.5.0-TEST/conf/3d.json");
	}

	@Test
	void when_deletingDefaultConfigOfVersion_should_deleteWholeVersionFolder() {
		// Init data: default launch config + default target: the whole version folder is
		// deleted, with all its builds and its current pointer
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisPackagePath",
				"resources/packages/weasis/package");
		OverrideConfigEntity overrideConfigEntity = this.buildOverrideConfigToDelete("build-42",
				LaunchConfigType.DEFAULT.getCode(), TargetType.DEFAULT);

		// Mock
		Mockito.when(this.s3Service.deleteS3Objects(any())).thenReturn(CompletableFuture.completedFuture(null));

		// Call method
		this.packageService.deleteResourcePackageVersion(overrideConfigEntity);

		// Test results
		ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
		Mockito.verify(this.s3Service, Mockito.times(1)).deleteS3Objects(captor.capture());
		AssertionsForClassTypes.assertThat(captor.getValue()).isEqualTo("resources/packages/weasis/package/4.5.0-TEST");
		Mockito.verify(this.overrideConfigService, Mockito.times(1))
			.deleteAllOverrideConfigEntitiesByPackageVersion(overrideConfigEntity.getPackageVersion());
		Mockito.verify(this.packageVersionRepository, Mockito.times(1))
			.delete(overrideConfigEntity.getPackageVersion());
	}

	@Test
	void when_retrievingAvailablePackageVersionToUse_should_returnCorrectVersion() {
		// Mock
		PackageVersionEntity packageVersionEntity401 = new PackageVersionEntity();
		packageVersionEntity401.setVersionNumber("4.0.1");
		PackageVersionEntity packageVersionEntity402MGR = new PackageVersionEntity();
		packageVersionEntity402MGR.setVersionNumber("4.0.2");
		packageVersionEntity402MGR.setQualifier("-MGR");

		Mockito.when(this.cacheService.getPackageVersion(Mockito.eq("4.0.3-MGR")))
			.thenReturn(packageVersionEntity402MGR);
		Mockito.when(this.cacheService.getPackageVersion(Mockito.eq("4.0.2" + PackageUtil.NO_QUALIFIER)))
			.thenReturn(packageVersionEntity401);
		Mockito.when(this.cacheService.getPackageVersion(Mockito.eq("4.0.3" + PackageUtil.NO_QUALIFIER)))
			.thenReturn(packageVersionEntity401);
		Mockito.when(this.cacheService.getPackageVersion(Mockito.eq("4.0.2-MGR")))
			.thenReturn(packageVersionEntity402MGR);
		ReflectionTestUtils.setField(this.packageService, "defaultPackageVersionNumber", "4.0.2");

		// Call and test method
		PackageVersionEntity toTest = this.packageService.retrieveAvailablePackageVersionToUse("4.0.3", "-MGR");
		AssertionsForClassTypes.assertThat(toTest.getVersionNumber() + toTest.getQualifier()).isEqualTo("4.0.2-MGR");

		toTest = this.packageService.retrieveAvailablePackageVersionToUse(null, null);
		AssertionsForClassTypes.assertThat(toTest.getVersionNumber()).isEqualTo("4.0.1");
		AssertionsForClassTypes.assertThat(toTest.getQualifier()).isNull();

		toTest = this.packageService.retrieveAvailablePackageVersionToUse("4.0.3", null);
		AssertionsForClassTypes.assertThat(toTest.getVersionNumber()).isEqualTo("4.0.1");
		AssertionsForClassTypes.assertThat(toTest.getQualifier()).isNull();

		toTest = this.packageService.retrieveAvailablePackageVersionToUse(null, "-MGR");
		AssertionsForClassTypes.assertThat(toTest.getVersionNumber() + toTest.getQualifier()).isEqualTo("4.0.2-MGR");
	}

	@Test
	void when_versionAlreadyInstalledOnServer_shouldReturnFalse() throws IOException {
		// OverrideConfigEntity
		OverrideConfigEntity overrideConfigEntity = new OverrideConfigEntity();
		WeasisPropertyEntity weasisPropertyEntity = new WeasisPropertyEntity();
		weasisPropertyEntity.setCode("weasis.version");
		weasisPropertyEntity.setValue("4.5.2-MGR");
		overrideConfigEntity.setWeasisPropertyEntities(List.of(weasisPropertyEntity));

		// MinimalReleaseVersions
		MinimalReleaseVersion minimalReleaseVersionBase = new MinimalReleaseVersion();
		MinimalReleaseVersion minimalReleaseVersion4Digits = new MinimalReleaseVersion();
		minimalReleaseVersionBase.setReleaseVersion("4.5.2");
		minimalReleaseVersionBase.setMinimalVersion("4.5.0");
		minimalReleaseVersion4Digits.setReleaseVersion("4.5.2.4");
		minimalReleaseVersion4Digits.setMinimalVersion("4.5.0");
		List<MinimalReleaseVersion> minimalReleaseVersions = List.of(minimalReleaseVersionBase,
				minimalReleaseVersion4Digits);

		// Built inputStream
		try (InputStream fileData = buildFileData(overrideConfigEntity, minimalReleaseVersions)) {

			// Mock: version already installed on server
			Mockito.when(this.packageVersionRepository.findByVersionNumberAndQualifier(Mockito.any(), Mockito.any()))
				.thenReturn(Optional.of(new PackageVersionEntity()));

			// Test service
			AssertionsForClassTypes.assertThat(this.packageService.isImportCoherent(fileData)).isFalse();
		}
	}

	@Test
	void when_baseVersionIsNotPresent_shouldReturnFalse() throws IOException {
		// OverrideConfigEntity
		OverrideConfigEntity overrideConfigEntity = new OverrideConfigEntity();
		WeasisPropertyEntity weasisPropertyEntity = new WeasisPropertyEntity();
		weasisPropertyEntity.setCode("weasis.version");
		weasisPropertyEntity.setValue("4.5.2-MGR");
		overrideConfigEntity.setWeasisPropertyEntities(List.of(weasisPropertyEntity));

		// MinimalReleaseVersions
		MinimalReleaseVersion minimalReleaseVersion4Digits = new MinimalReleaseVersion();
		minimalReleaseVersion4Digits.setReleaseVersion("4.5.2.4");
		minimalReleaseVersion4Digits.setMinimalVersion("4.5.0");
		List<MinimalReleaseVersion> minimalReleaseVersions = List.of(minimalReleaseVersion4Digits);

		// Built inputStream
		try (InputStream fileData = buildFileData(overrideConfigEntity, minimalReleaseVersions)) {

			// Mock: version already installed on server
			Mockito.when(this.packageVersionRepository.findByVersionNumberAndQualifier(Mockito.any(), Mockito.any()))
				.thenReturn(Optional.empty());

			// Test service
			AssertionsForClassTypes.assertThat(this.packageService.isImportCoherent(fileData)).isFalse();
		}
	}

	@Test
	void when_versionPreviousVersionsMissing_shouldReturnFalse() throws IOException {
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisMappingMinimalVersionPath",
				"test");

		// OverrideConfigEntity
		OverrideConfigEntity overrideConfigEntity = new OverrideConfigEntity();
		WeasisPropertyEntity weasisPropertyEntity = new WeasisPropertyEntity();
		weasisPropertyEntity.setCode("weasis.version");
		weasisPropertyEntity.setValue("4.5.2-MGR");
		overrideConfigEntity.setWeasisPropertyEntities(List.of(weasisPropertyEntity));

		// MinimalReleaseVersions
		MinimalReleaseVersion minimalReleaseVersionBase = new MinimalReleaseVersion();
		MinimalReleaseVersion minimalReleaseVersion4Digits = new MinimalReleaseVersion();
		minimalReleaseVersionBase.setReleaseVersion("4.5.2");
		minimalReleaseVersionBase.setMinimalVersion("4.5.0");
		minimalReleaseVersion4Digits.setReleaseVersion("4.5.2.4");
		minimalReleaseVersion4Digits.setMinimalVersion("4.5.0");
		List<MinimalReleaseVersion> minimalReleaseVersions = List.of(minimalReleaseVersionBase,
				minimalReleaseVersion4Digits);

		// Built inputStream
		try (InputStream fileData = buildFileData(overrideConfigEntity, minimalReleaseVersions)) {

			// Mock: version not already installed on server
			Mockito.when(this.packageVersionRepository.findByVersionNumberAndQualifier(Mockito.any(), Mockito.any()))
				.thenReturn(Optional.empty());
			// Mock: retrieve previous versions
			List<MinimalReleaseVersion> list = new ArrayList<>();
			MinimalReleaseVersion minimalReleaseVersion362 = new MinimalReleaseVersion();
			minimalReleaseVersion362.setReleaseVersion("3.6.2");
			minimalReleaseVersion362.setMinimalVersion("3.6.0");
			minimalReleaseVersion362.setI18nVersion("4.0.0-SNAPSHOT");
			list.add(minimalReleaseVersion362);
			InputStream inputStream = buildInputStreamPreviousVersionsCompatibility(list);
			InputStream inputStream2 = buildInputStreamPreviousVersionsCompatibility(list);
			Mockito.when(this.s3Service.retrieveS3Object(Mockito.anyString())).thenReturn(inputStream, inputStream2);
			// Mock: S3 key exists
			Mockito.when(this.s3Service.doesS3KeyExists(Mockito.eq("test"))).thenReturn(true);

			// Test service
			AssertionsForClassTypes.assertThat(this.packageService.isImportCoherent(fileData)).isFalse();
		}
	}

	@Test
	void when_inputValid_shouldReturnTrue() throws IOException {
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisMappingMinimalVersionPath",
				"test");

		// OverrideConfigEntity
		OverrideConfigEntity overrideConfigEntity = new OverrideConfigEntity();
		WeasisPropertyEntity weasisPropertyEntity = new WeasisPropertyEntity();
		weasisPropertyEntity.setCode("weasis.version");
		weasisPropertyEntity.setValue("4.5.2-MGR");
		overrideConfigEntity.setWeasisPropertyEntities(List.of(weasisPropertyEntity));

		// MinimalReleaseVersions
		MinimalReleaseVersion minimalReleaseVersion362 = new MinimalReleaseVersion();
		minimalReleaseVersion362.setReleaseVersion("3.6.2");
		minimalReleaseVersion362.setMinimalVersion("3.6.0");
		minimalReleaseVersion362.setI18nVersion("4.0.0-SNAPSHOT");
		MinimalReleaseVersion minimalReleaseVersionBase = new MinimalReleaseVersion();
		MinimalReleaseVersion minimalReleaseVersion4Digits = new MinimalReleaseVersion();
		minimalReleaseVersionBase.setReleaseVersion("4.5.2");
		minimalReleaseVersionBase.setMinimalVersion("4.5.0");
		minimalReleaseVersion4Digits.setReleaseVersion("4.5.2.4");
		minimalReleaseVersion4Digits.setMinimalVersion("4.5.0");
		List<MinimalReleaseVersion> minimalReleaseVersions = List.of(minimalReleaseVersion362,
				minimalReleaseVersionBase, minimalReleaseVersion4Digits);

		// Built inputStream
		try (InputStream fileData = buildFileData(overrideConfigEntity, minimalReleaseVersions)) {

			// Mock: version not already installed on server
			Mockito.when(this.packageVersionRepository.findByVersionNumberAndQualifier(Mockito.any(), Mockito.any()))
				.thenReturn(Optional.empty());
			// Mock: retrieve previous versions
			List<MinimalReleaseVersion> list = new ArrayList<>();
			list.add(minimalReleaseVersion362);
			InputStream inputStream = buildInputStreamPreviousVersionsCompatibility(list);
			InputStream inputStream2 = buildInputStreamPreviousVersionsCompatibility(list);
			Mockito.when(this.s3Service.retrieveS3Object(Mockito.anyString())).thenReturn(inputStream, inputStream2);
			// Mock: S3 key exists
			Mockito.when(this.s3Service.doesS3KeyExists(Mockito.eq("test"))).thenReturn(true);

			// Test service
			AssertionsForClassTypes.assertThat(this.packageService.isImportCoherent(fileData)).isTrue();
		}
	}

	@Test
	void when_compatibilityFileHasVersionGreaterThanVersionToUpload_shouldReturnFalse() throws IOException {
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisMappingMinimalVersionPath",
				"test");

		// OverrideConfigEntity: version being uploaded is 4.5.2-MGR
		OverrideConfigEntity overrideConfigEntity = new OverrideConfigEntity();
		WeasisPropertyEntity weasisPropertyEntity = new WeasisPropertyEntity();
		weasisPropertyEntity.setCode("weasis.version");
		weasisPropertyEntity.setValue("4.5.2-MGR");
		overrideConfigEntity.setWeasisPropertyEntities(List.of(weasisPropertyEntity));

		// MinimalReleaseVersions: contains a version (4.6.0) greater than the version to
		// upload
		MinimalReleaseVersion minimalReleaseVersionBase = new MinimalReleaseVersion();
		minimalReleaseVersionBase.setReleaseVersion("4.5.2");
		minimalReleaseVersionBase.setMinimalVersion("4.5.0");
		MinimalReleaseVersion minimalReleaseVersionGreater = new MinimalReleaseVersion();
		minimalReleaseVersionGreater.setReleaseVersion("4.6.0");
		minimalReleaseVersionGreater.setMinimalVersion("4.6.0");
		List<MinimalReleaseVersion> minimalReleaseVersions = List.of(minimalReleaseVersionBase,
				minimalReleaseVersionGreater);

		// Built inputStream
		try (InputStream fileData = buildFileData(overrideConfigEntity, minimalReleaseVersions)) {

			// Mock: version not already installed on server
			Mockito.when(this.packageVersionRepository.findByVersionNumberAndQualifier(Mockito.any(), Mockito.any()))
				.thenReturn(Optional.empty());

			// Test service: should be incoherent as a version in the compatibility
			// file (4.6.0) is greater than the version being uploaded (4.5.2-MGR)
			AssertionsForClassTypes.assertThat(this.packageService.isImportCoherent(fileData)).isFalse();
		}
	}

	private InputStream buildFileData(OverrideConfigEntity overrideConfigEntity,
			List<MinimalReleaseVersion> minimalReleaseVersions) throws IOException {
		// Create a ByteArrayOutputStream to hold zip content
		try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
				ZipOutputStream zos = new ZipOutputStream(baos)) {

			ObjectMapper objectMapper = new ObjectMapper();

			// === Base json ===

			// Serialize the object into JSON string
			String jsonContentOverrideConfigEntity = objectMapper.writeValueAsString(overrideConfigEntity);

			// Create a zip entry for the JSON file
			ZipEntry zipEntryBaseJsonFile = new ZipEntry(PropertiesFileName.BIN_DIST_WEASIS_CONF_BASE_JSON_FILE_PATH);
			zos.putNextEntry(zipEntryBaseJsonFile);
			// Write the serialized JSON content to the zip file
			byte[] bytesOverrideConfigEntity = jsonContentOverrideConfigEntity.getBytes();
			zos.write(bytesOverrideConfigEntity, 0, bytesOverrideConfigEntity.length);

			// === Version Compatibility ===

			// Serialize the object into JSON string
			String jsonContentMinimalReleaseVersions = JsonMapper.builder()
				.propertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE)
				.build()
				.writeValueAsString(minimalReleaseVersions);

			// Create a zip entry for the JSON file
			ZipEntry zipEntryVersionCompatibilityFile = new ZipEntry(PropertiesFileName.VERSION_COMPATIBILITY_PATH);
			zos.putNextEntry(zipEntryVersionCompatibilityFile);
			// Write the serialized JSON content to the zip file
			byte[] bytesMinimalReleaseVersions = jsonContentMinimalReleaseVersions.getBytes();
			zos.write(bytesMinimalReleaseVersions, 0, bytesMinimalReleaseVersions.length);

			// Close the zip entry
			zos.closeEntry();

			// Provide an InputStream from the ByteArrayOutputStream
			return new ByteArrayInputStream(baos.toByteArray());
		}
	}

	private InputStream buildInputStreamPreviousVersionsCompatibility(
			List<MinimalReleaseVersion> minimalReleaseVersions) throws IOException {
		ObjectMapper objectMapper = JsonMapper.builder()
			.propertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE)
			.build();
		String jsonString = objectMapper.writeValueAsString(minimalReleaseVersions);

		// Create an InputStream from the JSON string
		return new ByteArrayInputStream(jsonString.getBytes());
	}

	private static PackageVersionEntity packageVersion(String number, String qualifier, String jdk) {
		PackageVersionEntity entity = new PackageVersionEntity();
		entity.setVersionNumber(number);
		entity.setQualifier(qualifier);
		entity.setRequiresJdk(jdk);
		entity.setRequiresModules(jdk == null ? null : "java.base,java.desktop");
		entity.setRequiresBootstrap(jdk == null ? null : "1");
		return entity;
	}

	private void markInstalledInS3(String... versions) {
		for (String version : versions) {
			Mockito.when(this.cacheService
				.getPackageVersion(PackageServiceImpl.INSTALLED_PACKAGE_CACHE_KEY_PREFIX + version))
				.thenReturn(new PackageVersionEntity());
		}
	}

	@Test
	void should_selectInTheChannelOfTheServer_when_selectingByFacts() {
		markInstalledInS3("5.0.2", "5.1.0", "5.2.0", "5.3.0-SNAPSHOT", "4.8.0");
		Mockito.when(this.packageVersionRepository.findAll())
			.thenReturn(List.of(packageVersion("5.0.2", null, "25"), packageVersion("5.1.0", null, "25"),
					packageVersion("5.2.0", null, "27"), packageVersion("5.3.0", "-SNAPSHOT", "25"),
					packageVersion("4.8.0", null, null)));
		ReflectionTestUtils.setField(this.packageService, "defaultPackageVersionQualifier", "");
		VersionFacts.Agent agent = VersionFacts.parseAgent("Weasis/5.0.1 (jv:25; bp:1)");
		List<String> modules = List.of("java.base", "java.desktop", "java.xml");

		// Default channel: no qualifier, the snapshot is not a candidate
		PackageEvaluator.Selection<PackageVersionEntity> selection = this.packageService
			.selectPackageVersionByFacts(agent, modules, null, List.of());
		assertThat(selection.served().ref().getVersionNumber()).isEqualTo("5.1.0");
		assertThat(selection.rejected()).hasSize(1);

		// The launch configuration pins the snapshot channel
		selection = this.packageService.selectPackageVersionByFacts(agent, modules, "-SNAPSHOT", List.of());
		assertThat(selection.served().ref().getVersionNumber()).isEqualTo("5.3.0");

		// No header of modules: nothing can be served
		selection = this.packageService.selectPackageVersionByFacts(agent, null, null, List.of());
		assertThat(selection.served()).isNull();
		assertThat(selection.refusal()).contains("does not report its modules");
	}

	@Test
	void should_serveOnlyPackagesInS3_when_theDatabaseKnowsMoreVersions() {
		Mockito.when(this.packageVersionRepository.findAll())
			.thenReturn(List.of(packageVersion("5.0.0", null, "25"), packageVersion("5.1.0", null, "25")));
		ReflectionTestUtils.setField(this.packageService, "defaultPackageVersionQualifier", "");
		VersionFacts.Agent agent = VersionFacts.parseAgent("Weasis/5.0.0 (jv:25; bp:1)");
		List<String> modules = List.of("java.base", "java.desktop");

		// Only 5.0.0 was in S3 at the last refresh: the newer 5.1.0 is not served
		markInstalledInS3("5.0.0");
		PackageEvaluator.Selection<PackageVersionEntity> selection = this.packageService
			.selectPackageVersionByFacts(agent, modules, null, List.of());
		assertEquals("5.0.0", selection.served().ref().getVersionNumber());

		// No package in S3: the client runs its installed package
		Mockito.reset(this.cacheService);
		selection = this.packageService.selectPackageVersionByFacts(agent, modules, null, List.of());
		assertNull(selection.served());
		assertEquals("no package of this major version is installed on the server", selection.refusal());
	}

	/**
	 * A client names, by the beginning of its digest, the launcher set that failed to start
	 * on it: the package of that set is skipped and the next one that suits it is served.
	 */
	@Test
	void should_skipThePackageWhoseLauncherSetFailed_when_theClientReportsIt() {
		PackageVersionEntity failing = packageVersion("5.1.0", null, "25");
		failing.setLauncherSet("abcdef1234567890" + "0".repeat(48));
		PackageVersionEntity previous = packageVersion("5.0.0", null, "25");
		previous.setLauncherSet("1234567890abcdef" + "0".repeat(48));
		Mockito.when(this.packageVersionRepository.findAll()).thenReturn(List.of(failing, previous));
		ReflectionTestUtils.setField(this.packageService, "defaultPackageVersionQualifier", "");
		markInstalledInS3("5.0.0", "5.1.0");
		VersionFacts.Agent agent = VersionFacts.parseAgent("Weasis/5.0.0 (jv:25; bp:1)");
		List<String> modules = List.of("java.base", "java.desktop");

		// No failure reported: the newest package
		assertEquals("5.1.0",
				this.packageService.selectPackageVersionByFacts(agent, modules, null, List.of())
					.served()
					.ref()
					.getVersionNumber());

		// Its launcher set failed on this client (the header is case-insensitive hex)
		PackageEvaluator.Selection<PackageVersionEntity> selection = this.packageService
			.selectPackageVersionByFacts(agent, modules, null, List.of("ABCDEF123456"));
		assertEquals("5.0.0", selection.served().ref().getVersionNumber());
		assertEquals("5.1.0 " + PackageEvaluator.FAILED_TO_START, selection.rejected().getFirst().toString());

		// Nothing else suits the client: a refusal, the client runs its installed package
		Mockito.when(this.packageVersionRepository.findAll()).thenReturn(List.of(failing));
		selection = this.packageService.selectPackageVersionByFacts(agent, modules, null, List.of("abcdef123456"));
		assertNull(selection.served());
		assertEquals("5.1.0 " + PackageEvaluator.FAILED_TO_START, selection.refusal());
	}

	/**
	 * The package served after a failure fails too: the client reports both sets, and
	 * neither package is served again.
	 */
	@Test
	void should_skipEveryPackageWhoseLauncherSetFailed_when_twoSetsFailedInTurn() {
		PackageVersionEntity newest = packageVersion("5.2.0", null, "25");
		newest.setLauncherSet("abcdef1234567890" + "0".repeat(48));
		PackageVersionEntity fallback = packageVersion("5.1.0", null, "25");
		fallback.setLauncherSet("1234567890abcdef" + "0".repeat(48));
		PackageVersionEntity oldest = packageVersion("5.0.0", null, "25");
		oldest.setLauncherSet("fedcba0987654321" + "0".repeat(48));
		Mockito.when(this.packageVersionRepository.findAll()).thenReturn(List.of(newest, fallback, oldest));
		ReflectionTestUtils.setField(this.packageService, "defaultPackageVersionQualifier", "");
		markInstalledInS3("5.0.0", "5.1.0", "5.2.0");
		VersionFacts.Agent agent = VersionFacts.parseAgent("Weasis/5.0.0 (jv:25; bp:1)");
		List<String> modules = List.of("java.base", "java.desktop");

		PackageEvaluator.Selection<PackageVersionEntity> selection = this.packageService.selectPackageVersionByFacts(
				agent, modules, null, VersionFacts.parseFailedLauncherSets("1234567890ab,abcdef123456"));

		assertEquals("5.0.0", selection.served().ref().getVersionNumber());
		assertEquals(2, selection.rejected().size());
	}

	@Test
	void should_recordTheDigestOfTheLauncherManifest_when_refreshingTheRequirements() throws Exception {
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisPackagePath", "packages");
		PackageVersionEntity packageVersion = new PackageVersionEntity();
		packageVersion.setId(5L);
		packageVersion.setVersionNumber("5.0.0");
		packageVersion.setBuildId("b1");
		packageVersion.setIntegrity("");
		LaunchConfigEntity defaultLaunchConfig = new LaunchConfigEntity();
		defaultLaunchConfig.setId(1L);
		Mockito.when(this.launchConfigRepository.findOptionalByNameIgnoreCase(LaunchConfigType.DEFAULT.getCode()))
			.thenReturn(Optional.of(defaultLaunchConfig));
		Mockito.when(this.packageVersionRepository.findAll()).thenReturn(List.of(packageVersion));
		WeasisPropertyEntity manifestProperty = new WeasisPropertyEntity();
		manifestProperty.setCode("weasis.launcher.sha256");
		manifestProperty.setValue("${weasis.codebase.url}/launcher/launcher.sha256");
		OverrideConfigEntity defaultConfig = new OverrideConfigEntity();
		defaultConfig.getWeasisPropertyEntities().add(manifestProperty);
		Mockito.when(this.overrideConfigService.retrieveDefaultGroupProperties(5L, 1L)).thenReturn(defaultConfig);
		byte[] manifest = "7138b8eb  weasis-launcher.jar\n".getBytes(StandardCharsets.UTF_8);
		String manifestKey = "packages/5.0.0/b1/launcher/launcher.sha256";
		Mockito.when(this.s3Service.doesS3KeyExists(manifestKey)).thenReturn(true);
		Mockito.when(this.s3Service.retrieveS3Object(manifestKey))
			.thenAnswer(invocation -> new ByteArrayInputStream(manifest));

		ReflectionTestUtils.invokeMethod(this.packageService, "refreshPackageRequirements");

		// The digest the client computes on the same bytes to name the set
		Assertions.assertEquals(
				HexFormat.of()
					.formatHex(MessageDigest.getInstance("SHA-256").digest(manifest)),
				packageVersion.getLauncherSet());
		Assertions.assertTrue(PackageServiceImpl.hasLauncherSet(packageVersion,
				List.of(packageVersion.getLauncherSet().substring(0, 12).toUpperCase())));
	}

	@Test
	void should_nameTheOtherChannel_when_theMajorIsOnlyInstalledThere() {
		markInstalledInS3("5.0.0-SNAPSHOT", "4.8.1");
		Mockito.when(this.packageVersionRepository.findAll())
			.thenReturn(List.of(packageVersion("5.0.0", "-SNAPSHOT", "25"), packageVersion("4.8.1", null, null)));
		ReflectionTestUtils.setField(this.packageService, "defaultPackageVersionQualifier", "");
		List<String> modules = List.of("java.base", "java.desktop");

		// A 5 client served the release channel: the only 5 package is a snapshot
		PackageEvaluator.Selection<PackageVersionEntity> selection = this.packageService
			.selectPackageVersionByFacts(VersionFacts.parseAgent("Weasis/5.0.0 (jv:25; bp:1)"), modules, null, List.of());
		assertThat(selection.served()).isNull();
		assertThat(selection.refusal())
			.isEqualTo("5.0.0-SNAPSHOT is not in the release channel, the one this launch asks for");

		// The other way round
		selection = this.packageService
			.selectPackageVersionByFacts(VersionFacts.parseAgent("Weasis/5.0.0 (jv:25; bp:1)"), modules, "-BETA", List.of());
		assertThat(selection.refusal()).contains("is not in the channel -BETA");

		// No package of the major at all: the plain message stays
		selection = this.packageService
			.selectPackageVersionByFacts(VersionFacts.parseAgent("Weasis/6.0.0 (jv:25; bp:1)"), modules, null, List.of());
		assertThat(selection.refusal()).isEqualTo("no package of this major version is installed on the server");
	}

	@Test
	void should_requireTheRequirements_when_importingAWeasis5Package() {
		OverrideConfigEntity config = new OverrideConfigEntity();
		assertThat(PackageServiceImpl.declaresUsableRequirements("4.8.0", config)).isTrue();
		assertThat(PackageServiceImpl.declaresUsableRequirements("5.0.0-beta.1", config)).isFalse();
		for (String[] kv : new String[][] { { "weasis.requires.jdk", "25" },
				{ "weasis.requires.modules", "java.base,java.desktop" }, { "weasis.requires.bootstrap", "1" } }) {
			WeasisPropertyEntity property = new WeasisPropertyEntity();
			property.setCode(kv[0]);
			property.setValue(kv[1]);
			config.getWeasisPropertyEntities().add(property);
		}
		assertThat(PackageServiceImpl.declaresUsableRequirements("5.0.0-beta.1", config)).isTrue();
	}

	@Test
	void should_acceptPreReleaseQualifiers_when_checkingTheVersionToImport() {
		assertThat("5.0.0-beta.1").matches(PackageServiceImpl.VERIFY_WEASIS_NATIVE_VERSION_REGEX);
		assertThat("5.0.0-RC1-SNAPSHOT").matches(PackageServiceImpl.VERIFY_WEASIS_NATIVE_VERSION_REGEX);
		assertThat("4.5.0.1-MGR").matches(PackageServiceImpl.VERIFY_WEASIS_NATIVE_VERSION_REGEX);
		assertThat("5.0.0-").doesNotMatch(PackageServiceImpl.VERIFY_WEASIS_NATIVE_VERSION_REGEX);
		assertThat("5.0").doesNotMatch(PackageServiceImpl.VERIFY_WEASIS_NATIVE_VERSION_REGEX);
	}

	/**
	 * The base.json of a Weasis 5 build (5.0.0-SNAPSHOT of 2026-11-08): plugin
	 * categories, an integrity object beside the preferences, the three requirements.
	 */
	@Test
	void should_readTheVersion_when_importingAWeasis5Package() throws Exception {
		ByteArrayOutputStream zip = new ByteArrayOutputStream();
		try (ZipOutputStream zos = new ZipOutputStream(zip);
				InputStream baseJson = this.getClass().getResourceAsStream("/weasis/weasis5/base.json")) {
			zos.putNextEntry(new ZipEntry("bin-dist/weasis/conf/base.json"));
			baseJson.transferTo(zos);
			zos.closeEntry();
		}

		String version = this.packageService
			.checkWeasisNativeVersionToUpload(new ByteArrayInputStream(zip.toByteArray()));

		assertThat(version).isEqualTo("5.0.0-SNAPSHOT");
	}

	/**
	 * The group configurations are rebuilt from properties: the integrity object of the
	 * package is read once from its base.json in S3, then kept with the version.
	 */
	@Test
	void should_recordTheIntegrityOfThePackage_when_refreshingTheRequirements() {
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisPackagePath", "packages");
		PackageVersionEntity packageVersion = new PackageVersionEntity();
		packageVersion.setId(5L);
		packageVersion.setVersionNumber("5.0.0");
		packageVersion.setQualifier("-SNAPSHOT");
		packageVersion.setBuildId("b1");
		LaunchConfigEntity defaultLaunchConfig = new LaunchConfigEntity();
		defaultLaunchConfig.setId(1L);
		Mockito.when(this.launchConfigRepository.findOptionalByNameIgnoreCase(LaunchConfigType.DEFAULT.getCode()))
			.thenReturn(Optional.of(defaultLaunchConfig));
		Mockito.when(this.packageVersionRepository.findAll()).thenReturn(List.of(packageVersion));
		String baseJsonKey = "packages/5.0.0-SNAPSHOT/b1/conf/base.json";
		Mockito.when(this.s3Service.doesS3KeyExists(baseJsonKey)).thenReturn(true);
		Mockito.when(this.s3Service.retrieveS3Object(baseJsonKey))
			.thenAnswer(invocation -> this.getClass().getResourceAsStream("/weasis/weasis5/base.json"));

		ReflectionTestUtils.invokeMethod(this.packageService, "refreshPackageRequirements");

		Assertions.assertTrue(packageVersion.getIntegrity().startsWith("{\"algorithm\":\"sha256\""),
				packageVersion.getIntegrity());
		Assertions.assertTrue(packageVersion.getIntegrity().contains("\"weasis-launcher.jar\""));
		Mockito.verify(this.packageVersionRepository).saveAll(List.of(packageVersion));

		// Read once: a second refresh does not ask S3 again
		ReflectionTestUtils.invokeMethod(this.packageService, "refreshPackageRequirements");
		Mockito.verify(this.s3Service, Mockito.times(1)).retrieveS3Object(baseJsonKey);
		// Without base.json.sig the package is not trusted: the hub will not sign it
		Assertions.assertEquals("", packageVersion.getIntegrityKey());
	}

	/**
	 * The hub signs again only the integrity of a package whose base.json is signed by a
	 * trusted key: the signature beside it in S3 is verified on the exact bytes read.
	 */
	@Test
	void should_recordTheKeyThatSignedThePackage_when_itsSignatureVerifies() throws Exception {
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisPackagePath", "packages");
		PackageVersionEntity packageVersion = new PackageVersionEntity();
		packageVersion.setId(5L);
		packageVersion.setVersionNumber("5.0.0");
		packageVersion.setBuildId("b1");
		LaunchConfigEntity defaultLaunchConfig = new LaunchConfigEntity();
		defaultLaunchConfig.setId(1L);
		Mockito.when(this.launchConfigRepository.findOptionalByNameIgnoreCase(LaunchConfigType.DEFAULT.getCode()))
			.thenReturn(Optional.of(defaultLaunchConfig));
		Mockito.when(this.packageVersionRepository.findAll()).thenReturn(List.of(packageVersion));
		String baseJsonKey = "packages/5.0.0/b1/conf/base.json";
		byte[] baseJson;
		try (var in = this.getClass().getResourceAsStream("/weasis/weasis5/base.json")) {
			baseJson = in.readAllBytes();
		}
		byte[] signature = "weasis-release-2026:c2ln\n".getBytes(java.nio.charset.StandardCharsets.UTF_8);
		Mockito.when(this.s3Service.doesS3KeyExists(baseJsonKey)).thenReturn(true);
		Mockito.when(this.s3Service.doesS3KeyExists(baseJsonKey + ".sig")).thenReturn(true);
		Mockito.when(this.s3Service.retrieveS3Object(baseJsonKey))
			.thenAnswer(invocation -> new java.io.ByteArrayInputStream(baseJson));
		Mockito.when(this.s3Service.retrieveS3Object(baseJsonKey + ".sig"))
			.thenAnswer(invocation -> new java.io.ByteArrayInputStream(signature));
		Mockito.when(this.packageSignatureVerifier.verify(baseJson, signature))
			.thenReturn(Optional.of("weasis-release-2026"));

		ReflectionTestUtils.invokeMethod(this.packageService, "refreshPackageRequirements");

		Assertions.assertEquals("weasis-release-2026", packageVersion.getIntegrityKey());
		Assertions.assertTrue(packageVersion.getIntegrity().contains("\"weasis-launcher.jar\""));

		// Genuine but older than the floor: not signed again by the hub
		packageVersion.setIntegrity(null);
		Mockito.when(this.packageSignatureVerifier.isBelowFloor(Mockito.any())).thenReturn(true);
		ReflectionTestUtils.invokeMethod(this.packageService, "refreshPackageRequirements");
		Assertions.assertEquals("", packageVersion.getIntegrityKey());

		// A signature that does not verify: the digests are kept for preview clients, unsigned
		packageVersion.setIntegrity(null);
		Mockito.when(this.packageSignatureVerifier.verify(baseJson, signature)).thenReturn(Optional.empty());
		ReflectionTestUtils.invokeMethod(this.packageService, "refreshPackageRequirements");
		Assertions.assertEquals("", packageVersion.getIntegrityKey());
		Assertions.assertTrue(packageVersion.getIntegrity().contains("\"weasis-launcher.jar\""));
	}

	/**
	 * The signature of a served configuration is decided on the base.json read from S3,
	 * never on the database: read once per package and build, its properties as signed.
	 */
	@Test
	void should_readTheSignedPackageFromS3_when_aConfigurationIsServed() throws Exception {
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisPackagePath", "packages");
		PackageVersionEntity packageVersion = new PackageVersionEntity();
		packageVersion.setId(5L);
		packageVersion.setVersionNumber("5.0.0");
		packageVersion.setBuildId("b1");
		// Tampered columns are not used
		packageVersion.setIntegrity("{}");
		packageVersion.setIntegrityKey("weasis-release-2026");
		String baseJsonKey = "packages/5.0.0/b1/conf/base.json";
		byte[] baseJson;
		try (var in = this.getClass().getResourceAsStream("/weasis/weasis5/base.json")) {
			baseJson = in.readAllBytes();
		}
		Mockito.when(this.s3Service.doesS3KeyExists(baseJsonKey)).thenReturn(true);
		Mockito.when(this.s3Service.retrieveS3Object(baseJsonKey))
			.thenAnswer(invocation -> new java.io.ByteArrayInputStream(baseJson));

		var signedPackage = this.packageService.retrieveSignedPackage(packageVersion).orElseThrow();

		// No base.json.sig in S3: not signed, whatever the database says
		Assertions.assertFalse(signedPackage.isSigned());
		Assertions.assertTrue(signedPackage.integrity().contains("\"weasis-launcher.jar\""));
		Assertions.assertEquals("core-only", signedPackage.properties().get("weasis.plugins.policy"));
		// Read once per build
		this.packageService.retrieveSignedPackage(packageVersion);
		Mockito.verify(this.s3Service, Mockito.times(1)).retrieveS3Object(baseJsonKey);
	}

	@Test
	void should_findTheTranslationsAPackageCarries_once_perBuild() {
		ReflectionTestUtils.setField(this.packageService, "viewerHubResourcesPackagesWeasisPackagePath", "packages");
		PackageVersionEntity packageVersion = new PackageVersionEntity();
		packageVersion.setId(5L);
		packageVersion.setVersionNumber("5.0.0");
		packageVersion.setBuildId("b1");
		String key = "packages/5.0.0/b1/bundle-i18n/buildNumber.properties";
		Mockito.when(this.s3Service.doesS3KeyExists(key)).thenReturn(true);

		Assertions.assertTrue(this.packageService.hasBundledTranslations(packageVersion));
		Assertions.assertTrue(this.packageService.hasBundledTranslations(packageVersion));
		Mockito.verify(this.s3Service, Mockito.times(1)).doesS3KeyExists(key);
		// A 4.x package keeps the distribution uploaded apart
		PackageVersionEntity legacy = new PackageVersionEntity();
		legacy.setId(4L);
		legacy.setVersionNumber("4.6.0");
		Assertions.assertFalse(this.packageService.hasBundledTranslations(legacy));
	}

}
