package org.weasis.manager.back.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;
import org.weasis.manager.back.config.properties.EnvironmentOverrideProperties;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.model.version.MinimalReleaseVersion;
import org.weasis.manager.back.repository.LaunchConfigRepository;
import org.weasis.manager.back.repository.PackageVersionRepository;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.OverrideConfigService;
import org.weasis.manager.back.service.S3Service;
import org.weasis.manager.back.service.TargetService;
import org.weasis.manager.back.util.PackageUtil;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
@Slf4j
class PackageServiceImplTest {

	private final CacheService cacheServiceMock = Mockito.mock(CacheService.class);

	private final OverrideConfigService overrideConfigServiceMock = Mockito.mock(OverrideConfigService.class);

	private final TargetService targetServiceMock = Mockito.mock(TargetService.class);

	private final PackageVersionRepository packageVersionRepositoryMock = Mockito.mock(PackageVersionRepository.class);

	private final LaunchConfigRepository launchConfigRepositoryMock = Mockito.mock(LaunchConfigRepository.class);

	private final S3Service s3ServiceMock = Mockito.mock(S3Service.class);

	private final ApplicationEventPublisher applicationEventPublisherMock = Mockito
		.mock(ApplicationEventPublisher.class);

	private final EnvironmentOverrideProperties environmentOverridePropertiesMock = Mockito
		.mock(EnvironmentOverrideProperties.class);

	private PackageServiceImpl packageService;

	@BeforeEach
	public void setUp() {
		packageService = new PackageServiceImpl(cacheServiceMock, packageVersionRepositoryMock,
				overrideConfigServiceMock, launchConfigRepositoryMock, targetServiceMock, s3ServiceMock,
				applicationEventPublisherMock, environmentOverridePropertiesMock);
	}

	@Test
	void when_retrieveAvailableWeasisManagerPackageVersions_should_retrieveFolderNamesInWeasisPackage()
			throws IOException, URISyntaxException {
		// Call method
		Set<String> availableWeasisManagerPackageVersions = packageService
			.retrieveAvailableWeasisManagerPackageVersions(Files.list(Paths.get(
					Objects.requireNonNull(Thread.currentThread().getContextClassLoader().getResource("weasis/package"))
						.toURI())));

		// Test results
		assertThat(availableWeasisManagerPackageVersions.size()).isEqualTo(7);
		assertThat(availableWeasisManagerPackageVersions.containsAll(buildAvailableWeasisManagerPackageVersions()))
			.isTrue();
	}

	@NotNull
	private static Set<String> buildAvailableWeasisManagerPackageVersions() {
		return Set.of("4.0.3-TEST", "3.8.2-HUG", "4.0.2-TEST", "4.0.2-HUG", "3.8.2-TEST", "4.0.1", "4.1.0-HUG");
	}

	// @Test
	// TODO to reactivate and modify in order to test in local as now I take the path from
	// the volume + parameter path
	// Paths.get(weasisManagerResourcesPackagesWeasisMappingMinimalVersionPath)
	// void
	// when_retrievingMinimalVersions_should_deserializeFileContainingVersionsMapping()
	// throws IOException, URISyntaxException {
	// // Call method
	// List<MinimalReleaseVersion> minimalReleaseVersions =
	// packageService.retrieveMinimalReleaseVersions();
	//
	// // Test results
	// MinimalReleaseVersion minimalReleaseVersionExample = new MinimalReleaseVersion();
	// minimalReleaseVersionExample.setReleaseVersion("4.0.3");
	// minimalReleaseVersionExample.setMinimalVersion("4.0.0");
	// minimalReleaseVersionExample.setI18nVersion("3.0.0-SNAPSHOT");
	// assertThat(minimalReleaseVersions.size()).isEqualTo(13);
	// assertThat(minimalReleaseVersions.contains(minimalReleaseVersionExample)).isTrue();
	// }

	@Test
	void when_determiningAvailablePackageVersionMapping_should_mapCoherentVersions() {

		// init data
		Set<String> availableWeasisManagerPackageVersions = buildAvailableWeasisManagerPackageVersions();
		List<MinimalReleaseVersion> minimalReleaseVersions = buildMinimalReleaseVersions();

		// To compare
		Map<String, String> toCompare = buildAvailablePackageVersionMappingToCompare();

		// Call method
		Map<String, String> availablePackageVersionMapping = packageService
			.determineAvailablePackageVersionMapping(availableWeasisManagerPackageVersions, minimalReleaseVersions);

		// Test results
		assertThat(availablePackageVersionMapping.size()).isEqualTo(39);
		assertThat(availablePackageVersionMapping.equals(toCompare)).isTrue();
	}

	// @Test
	// TODO to reactivate and modify in order to test in local as now I take the path from
	// the volume
	void when_refreshingAvailablePackageVersionMapping_should_callCacheServiceToRefreshCache() {
		// Mock
		Mockito.when(packageVersionRepositoryMock.findByVersionNumberAndQualifier(anyString(), anyString()))
			.thenReturn(new PackageVersionEntity());

		// Call method
		packageService.refreshAvailablePackageVersion();

		// Test results
		Mockito.verify(cacheServiceMock, Mockito.atLeastOnce()).removePackageVersion(Mockito.any());
		Mockito.verify(packageVersionRepositoryMock, Mockito.atLeastOnce())
			.findByVersionNumberAndQualifier(anyString(), anyString());
		Mockito.verify(cacheServiceMock, Mockito.atLeast(1)).putPackageVersion(Mockito.any(), Mockito.any());
	}

	@Test
	void when_retrievingAvailablePackageVersionToUse_should_returnCorrectVersion() {
		// Mock
		PackageVersionEntity packageVersionEntity401 = new PackageVersionEntity();
		packageVersionEntity401.setVersionNumber("4.0.1");
		PackageVersionEntity packageVersionEntity402HUG = new PackageVersionEntity();
		packageVersionEntity402HUG.setVersionNumber("4.0.2");
		packageVersionEntity402HUG.setQualifier("-HUG");

		Mockito.when(cacheServiceMock.getPackageVersion(Mockito.eq("4.0.3-HUG")))
			.thenReturn(packageVersionEntity402HUG);
		Mockito.when(cacheServiceMock.getPackageVersion(Mockito.eq("4.0.2" + PackageUtil.NO_QUALIFIER)))
			.thenReturn(packageVersionEntity401);
		Mockito.when(cacheServiceMock.getPackageVersion(Mockito.eq("4.0.3" + PackageUtil.NO_QUALIFIER)))
			.thenReturn(packageVersionEntity401);
		Mockito.when(cacheServiceMock.getPackageVersion(Mockito.eq("4.0.2-HUG")))
			.thenReturn(packageVersionEntity402HUG);
		ReflectionTestUtils.setField(packageService, "defaultPackageVersionNumber", "4.0.2");

		// Call and test method
		PackageVersionEntity toTest = packageService.retrieveAvailablePackageVersionToUse("4.0.3", "-HUG");
		assertThat(toTest.getVersionNumber() + toTest.getQualifier()).isEqualTo("4.0.2-HUG");

		toTest = packageService.retrieveAvailablePackageVersionToUse(null, null);
		assertThat(toTest.getVersionNumber()).isEqualTo("4.0.1");
		assertThat(toTest.getQualifier()).isNull();

		toTest = packageService.retrieveAvailablePackageVersionToUse("4.0.3", null);
		assertThat(toTest.getVersionNumber()).isEqualTo("4.0.1");
		assertThat(toTest.getQualifier()).isNull();

		toTest = packageService.retrieveAvailablePackageVersionToUse(null, "-HUG");
		assertThat(toTest.getVersionNumber() + toTest.getQualifier()).isEqualTo("4.0.2-HUG");
	}

	@NotNull
	private static Map<String, String> buildAvailablePackageVersionMappingToCompare() {
		Map<String, String> toCompare = new HashMap<>();
		toCompare.put("3.8.2-HUG", "3.8.2-HUG");
		toCompare.put("4.0.2-TEST", "4.0.3-TEST");
		toCompare.put("4.0.0-HUG", "4.0.2-HUG");
		toCompare.put("4.0.1-HUG", "4.0.2-HUG");
		toCompare.put("3.6.1-TEST", null);
		toCompare.put("3.7.1-TEST", "3.8.2-TEST");
		toCompare.put("3.7.0-HUG", "3.8.2-HUG");
		toCompare.put("3.6.0-NO_QUALIFIER", null);
		toCompare.put("4.0.2-NO_QUALIFIER", "4.0.1");
		toCompare.put("4.0.3-NO_QUALIFIER", "4.0.1");
		toCompare.put("4.0.0-TEST", "4.0.3-TEST");
		toCompare.put("3.6.2-NO_QUALIFIER", null);
		toCompare.put("4.0.3-TEST", "4.0.3-TEST");
		toCompare.put("3.6.1-NO_QUALIFIER", null);
		toCompare.put("3.7.1-HUG", "3.8.2-HUG");
		toCompare.put("3.7.0-NO_QUALIFIER", null);
		toCompare.put("4.0.2-HUG", "4.0.2-HUG");
		toCompare.put("3.6.2-TEST", null);
		toCompare.put("3.8.2-TEST", "3.8.2-TEST");
		toCompare.put("4.1.0-TEST", null);
		toCompare.put("4.1.0-HUG", "4.1.0-HUG");
		toCompare.put("3.8.0-HUG", "3.8.2-HUG");
		toCompare.put("4.0.3-HUG", "4.0.2-HUG");
		toCompare.put("3.6.1-HUG", null);
		toCompare.put("3.7.1-NO_QUALIFIER", null);
		toCompare.put("3.8.1-NO_QUALIFIER", null);
		toCompare.put("4.1.0-NO_QUALIFIER", null);
		toCompare.put("4.0.1-TEST", "4.0.3-TEST");
		toCompare.put("3.6.0-HUG", null);
		toCompare.put("3.8.0-NO_QUALIFIER", null);
		toCompare.put("4.0.1-NO_QUALIFIER", "4.0.1");
		toCompare.put("3.8.2-NO_QUALIFIER", null);
		toCompare.put("4.0.0-NO_QUALIFIER", "4.0.1");
		toCompare.put("3.6.2-HUG", null);
		toCompare.put("3.8.1-HUG", "3.8.2-HUG");
		toCompare.put("3.8.1-TEST", "3.8.2-TEST");
		toCompare.put("3.6.0-TEST", null);
		toCompare.put("3.7.0-TEST", "3.8.2-TEST");
		toCompare.put("3.8.0-TEST", "3.8.2-TEST");
		return toCompare;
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
				new MinimalReleaseVersion("4.1.0", "4.1.0", "4.0.0-SNAPSHOT"));
	}

}
