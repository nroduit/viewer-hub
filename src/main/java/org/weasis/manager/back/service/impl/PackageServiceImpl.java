package org.weasis.manager.back.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.dataformat.javaprop.JavaPropsMapper;
import com.fasterxml.jackson.dataformat.javaprop.JavaPropsSchema;
import org.apache.maven.artifact.versioning.ComparableVersion;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.constant.PropertiesFileName;
import org.weasis.manager.back.controller.exception.TechnicalException;
import org.weasis.manager.back.entity.*;
import org.weasis.manager.back.model.version.MinimalReleaseVersion;
import org.weasis.manager.back.repository.LaunchConfigRepository;
import org.weasis.manager.back.repository.PackageVersionRepository;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.OverrideConfigService;
import org.weasis.manager.back.service.PackageService;
import org.weasis.manager.back.service.TargetService;
import org.weasis.manager.back.util.PackageUtil;
import org.weasis.manager.back.util.StringUtil;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class PackageServiceImpl implements PackageService {

	@Value("${weasis.package.version.default.number}")
	private String defaultPackageVersionNumber;

	@Value("${weasis.package.version.default.qualifier}")
	private String defaultPackageVersionQualifier;

	@Value("${weasis-manager.resources-packages.path}")
	private String weasisManagerResourcesPackagesPath;

	@Value("${weasis-manager.resources-packages.weasis.path}")
	private String weasisManagerResourcesPackagesWeasisPath;

	@Value("${weasis-manager.resources-packages.weasis.package.path}")
	private String weasisManagerResourcesPackagesWeasisPackagePath;

	@Value("${weasis-manager.resources-packages.weasis.i18n.path}")
	private String weasisManagerResourcesPackagesWeasisI18nPath;

	@Value("${weasis-manager.resources-packages.weasis.mapping-minimal-version.path}")
	private String weasisManagerResourcesPackagesWeasisMappingMinimalVersionPath;

	// Services
	private final CacheService cacheService;

	private final PackageVersionRepository packageVersionRepository;

	private final OverrideConfigService overrideConfigService;

	private final LaunchConfigRepository launchConfigRepository;

	private final TargetService targetService;

	/**
	 * Autowired constructor
	 */
	@Autowired
	public PackageServiceImpl(final CacheService cacheService, final PackageVersionRepository packageVersionRepository,
			final OverrideConfigService overrideConfigService, final LaunchConfigRepository launchConfigRepository,
			final TargetService targetService) {
		this.cacheService = cacheService;
		this.packageVersionRepository = packageVersionRepository;
		this.overrideConfigService = overrideConfigService;
		this.launchConfigRepository = launchConfigRepository;
		this.targetService = targetService;
	}

	@Override
	// Every 24h
	@Scheduled(fixedRate = 24 * 60 * 60 * 1000)
	public void refreshAvailablePackageVersion() {

		// new FileInputStream("/resources/packages/test.txt");

		// Load class path resources packages in volume if missing
		// TODO: to remove: no more resources-packages in classpath => everything is in
		// volume now
		// TODO: to remove only after import is done because some methods can be reused
		// loadInVolumeMissingWeasisClassPathResourcesPackages();

		// Check if the volume has a weasis folder + weasis/i18n + weasis/package in the
		// resources package. If not existing create them
		checkWeasisPackagesFoldersExistInVolumeOtherwiseCreateThem();

		// Check if json file containing the mapping of minimal versions is present
		if (doesMappingMinimalVersionFileExists()) {
			// TODO adapt to use volume resources instead of classpath resources
			try (Stream<Path> streamPaths = Files.list(Paths.get(weasisManagerResourcesPackagesWeasisPackagePath))) {

				// TODO to delete
				// try (Stream<Path> streamPaths = Files.list(Paths
				// .get(Objects.requireNonNull(Thread.currentThread().getContextClassLoader().getResource("weasis/package"))
				// .toURI()))) {

				// Retrieve list of available weasis-manager package versions
				Set<String> availableWeasisManagerPackageVersions = retrieveAvailableWeasisManagerPackageVersions(
						streamPaths);

				// Read mapping minimal version from existing releases
				List<MinimalReleaseVersion> minimalReleaseVersions = retrieveMinimalReleaseVersions();

				// Check if a package version is missing in DB and add it if necessary
				refreshPackageVersionInDb(availableWeasisManagerPackageVersions, minimalReleaseVersions);

				// Refresh cache
				refreshPackageVersionCache(determineAvailablePackageVersionMapping(
						availableWeasisManagerPackageVersions, minimalReleaseVersions));
			}
			catch (IOException | URISyntaxException e) {
				throw new TechnicalException(
						"Issue when trying to refresh package version: %s".formatted(e.getMessage()));
			}

			try (Stream<Path> streamPaths = Files.list(Paths.get(weasisManagerResourcesPackagesWeasisPackagePath))) {
				// Load configurations properties in db if not already present
				loadConfigurationPropertiesInDb(streamPaths);
			}
			catch (IOException e) {
				throw new TechnicalException(
						"Issue when trying to refresh package version: %s".formatted(e.getMessage()));
			}
		}
	}

	/**
	 * Check if json file containing the mapping of minimal versions is present.
	 * @return true if the file is present
	 */
	private boolean doesMappingMinimalVersionFileExists() {
		return Files.exists(Paths.get(weasisManagerResourcesPackagesWeasisMappingMinimalVersionPath))
				&& !Files.isDirectory(Paths.get(weasisManagerResourcesPackagesWeasisMappingMinimalVersionPath));
	}

	// /**
	// * Check the versions of weasis in the resource folder resources-packages/weasis
	// * compared to the versions stored in the volume. If a version is missing in the
	// * volume, add the version in the volume.
	// */
	// private void loadInVolumeMissingWeasisClassPathResourcesPackages() {
	//
	// // Check if the volume has a weasis folder + weasis/i18n + weasis/package in the
	// // resources package. If not existing create them
	// checkWeasisPackagesFoldersExistInVolumeOtherwiseCreateThem();
	//
	// // TODO: try this to test: for local classpath: marche pas pour jar..packeto?
	// URL location =
	// WeasisManagerApplication.class.getProtectionDomain().getCodeSource().getLocation();
	// Path path = null;
	// try {
	// path = Paths.get(location.toURI() + "weasis/package/");
	// }
	// catch (URISyntaxException e) {
	// throw new RuntimeException(e);
	// }
	// try (Stream<Path> pathStream = Files.list(path)) {
	// Set<String> strings = retrieveAvailableWeasisManagerPackageVersions(pathStream);
	// }
	// catch (IOException e) {
	// throw new RuntimeException(e);
	// }
	//
	// // // Compare packages and if not present in the volume, add them
	// // TODO: to set back
	// // try (Stream<Path> streamPathsClassPath = Files.list(Paths
	// //
	// .get(Objects.requireNonNull(Thread.currentThread().getContextClassLoader().getResource("weasis/package"))
	// // .toURI()));
	// // Stream<Path> streamPathsVolume = Files
	// // .list(Paths.get(weasisManagerResourcesPackagesWeasisPackagePath))) {
	//
	// // Compare packages and if not present in the volume, add them
	// try (Stream<Path> streamPathsClassPath = Files.list(Paths
	// .get(Objects.requireNonNull(Thread.currentThread().getContextClassLoader().getResource("weasis/package"))
	// .toURI()));
	// Stream<Path> streamPathsVolume = Files
	// .list(Paths.get(weasisManagerResourcesPackagesWeasisPackagePath))) {
	//
	// // Retrieve list of available weasis-manager package versions in classpath and
	// // in volume
	// Set<String> availableClassPathPackageVersions =
	// retrieveAvailableWeasisManagerPackageVersions(
	// streamPathsClassPath);
	// Set<String> availableVolumePackageVersions =
	// retrieveAvailableWeasisManagerPackageVersions(
	// streamPathsVolume);
	//
	// // Compare missing versions and add them in volume
	// addMissingVersionsInVolume(availableClassPathPackageVersions,
	// availableVolumePackageVersions);
	// }
	// catch (IOException | URISyntaxException e) {
	// throw new TechnicalException("Issue when trying to load missing classpath resources
	// in volume packages: %s"
	// .formatted(e.getMessage()));
	// }
	//
	// // Compare I18n: TODO same as package above
	//
	// // Check minimal version.json exist otherwise add it from classpath resources
	// // folder: TODO
	//
	// // try (Stream<Path> streamPaths =
	// // Files.list(Paths.get(weasisManagerDockerResourcesPackagePath))) {}
	// }

	// /**
	// * Compare missing versions and add them in volume
	// * @param availableClassPathPackageVersions
	// * @param availableVolumePackageVersions
	// */
	// private void addMissingVersionsInVolume(Set<String>
	// availableClassPathPackageVersions,
	// Set<String> availableVolumePackageVersions) {
	// // Compare missing versions
	// Set<String> missingVolumeVersionsComparedToClassPath =
	// availableClassPathPackageVersions.stream()
	// .filter(v -> !availableVolumePackageVersions.contains(v))
	// .collect(Collectors.toSet());
	//
	// // Add missing versions in volume
	//
	// missingVolumeVersionsComparedToClassPath.forEach(v -> {
	// try {
	// Path pathOrigin = Paths.get(Objects
	// .requireNonNull(Thread.currentThread().getContextClassLoader().getResource("weasis/package/"
	// + v))
	// .toURI());
	// Path pathDestination = Paths.get(weasisManagerResourcesPackagesWeasisPackagePath);
	// copyFolder(pathOrigin, pathDestination);
	// }
	// catch (URISyntaxException e) {
	// throw new TechnicalException(
	// "Issue when copying missing versions in volume: %s".formatted(e.getMessage()));
	// }
	// });
	//
	// }

	// public void copyFolder(Path src, Path dest) {
	// try (Stream<Path> stream = Files.walk(src)) {
	// stream.forEach(source -> copy(source, dest));
	// }
	// catch (IOException e) {
	// throw new TechnicalException("Issue when copying missing versions in volume:
	// %s".formatted(e.getMessage()));
	// }
	//
	// }
	//
	// private void copy(Path source, Path dest) {
	// try {
	// Files.copy(source, dest);
	// }
	// catch (Exception e) {
	// throw new TechnicalException("Issue when copying missing versions in volume:
	// %s".formatted(e.getMessage()));
	// }
	// }

	/**
	 * Check that weasis folder + weasis/i18n + weasis/package exist in the package
	 * resources folder in the volume otherwise create them
	 */
	private void checkWeasisPackagesFoldersExistInVolumeOtherwiseCreateThem() {
		// Package
		Path pathPackage = Paths.get(weasisManagerResourcesPackagesWeasisPackagePath);
		if (!(Files.exists(pathPackage) && Files.isDirectory(pathPackage))) {
			try {
				Files.createDirectories(pathPackage);
			}
			catch (IOException e) {
				throw new TechnicalException(
						"Issue when creating weasis/package directories in volume: %s".formatted(e.getMessage()));
			}
		}
		// I18n
		Path pathI18n = Paths.get(weasisManagerResourcesPackagesWeasisI18nPath);
		if (!(Files.exists(pathI18n) && Files.isDirectory(pathI18n))) {
			try {
				Files.createDirectories(pathI18n);
			}
			catch (IOException e) {
				throw new TechnicalException(
						"Issue when creating weasis/i18n directories in volume: %s".formatted(e.getMessage()));
			}
		}
	}

	@Override
	public PackageVersionEntity retrieveAvailablePackageVersionToUse(String weasisVersionRequested, String qualifier) {
		PackageVersionEntity availablePackageVersionToUse;
		// Retrieve default qualifier (handle no qualifier case)
		String defaultQualifierToUse = defaultPackageVersionQualifier == null
				|| defaultPackageVersionQualifier.isBlank() ? PackageUtil.NO_QUALIFIER : defaultPackageVersionQualifier;

		if (qualifier == null && weasisVersionRequested == null) {
			availablePackageVersionToUse = cacheService
				.getPackageVersion("%s%s".formatted(defaultPackageVersionNumber, defaultQualifierToUse));
		}
		else if (qualifier == null && weasisVersionRequested != null) {
			availablePackageVersionToUse = cacheService
				.getPackageVersion("%s%s".formatted(weasisVersionRequested, defaultQualifierToUse));
		}
		else if (qualifier != null && weasisVersionRequested == null) {
			availablePackageVersionToUse = cacheService
				.getPackageVersion("%s%s".formatted(defaultPackageVersionNumber, qualifier));
		}
		else {
			availablePackageVersionToUse = cacheService
				.getPackageVersion("%s%s".formatted(weasisVersionRequested, qualifier));
		}
		return availablePackageVersionToUse;
	}

	/**
	 * Check if a package version is missing in DB and add it if necessary
	 * @param availableWeasisManagerPackageVersions versions to evaluate
	 * @param minimalReleaseVersions minimal release versions
	 */
	private void refreshPackageVersionInDb(Set<String> availableWeasisManagerPackageVersions,
			List<MinimalReleaseVersion> minimalReleaseVersions) {
		// Retrieve all package versions in db
		List<PackageVersionEntity> existingVersionsInDb = packageVersionRepository.findAll();

		// Format the versions in xx.xx.xx-QUALIFIER
		List<String> formattedExistingVersionsInDb = existingVersionsInDb.stream()
			.map(e -> e.getQualifier() != null ? e.getVersionNumber() + e.getQualifier() : e.getVersionNumber())
			.toList();

		// Retrieve the versions available in the weasis/package but not set in the db
		List<String> versionsNotExistingInDb = new ArrayList<>(availableWeasisManagerPackageVersions.stream()
			.filter(Objects::nonNull)
			.filter(av -> !formattedExistingVersionsInDb.contains(av))
			.toList());

		// Case no hyphen
		Set<PackageVersionEntity> versionsToAddInDb = versionsNotExistingInDb.stream()
			.filter(v -> !v.contains(StringUtil.HYPHEN))
			.map(v -> {
				PackageVersionEntity packageVersionEntity = new PackageVersionEntity();
				packageVersionEntity.setVersionNumber(v);
				packageVersionEntity.setI18nVersion(retrieveI18nFromVersionNumber(v, minimalReleaseVersions));
				packageVersionEntity.setDescription("Version %s".formatted(v));
				return packageVersionEntity;
			})
			.collect(Collectors.toSet());

		// Case hyphen
		versionsToAddInDb.addAll(versionsNotExistingInDb.stream().filter(v -> v.contains(StringUtil.HYPHEN)).map(v -> {
			PackageVersionEntity packageVersionEntity = new PackageVersionEntity();
			String versionNumber = v.substring(0, v.indexOf(StringUtil.HYPHEN));
			packageVersionEntity.setVersionNumber(versionNumber);
			packageVersionEntity.setQualifier(v.substring(v.indexOf(StringUtil.HYPHEN)));
			packageVersionEntity.setI18nVersion(retrieveI18nFromVersionNumber(versionNumber, minimalReleaseVersions));
			packageVersionEntity.setDescription("Version %s".formatted(v));
			return packageVersionEntity;
		}).collect(Collectors.toSet()));

		// Save in the db the missing versions
		packageVersionRepository.saveAll(versionsToAddInDb);
	}

	/**
	 * Retrieve i18n version from version number in the list of minimal release version
	 * @param versionNumber version number to evaluate
	 * @param minimalReleaseVersions list of minimal release versions
	 * @return the i18n version found for the version number requested
	 */
	private String retrieveI18nFromVersionNumber(String versionNumber,
			List<MinimalReleaseVersion> minimalReleaseVersions) {
		String i18nVersionFound = null;
		if (versionNumber != null) {
			MinimalReleaseVersion minimalReleaseVersionFound = minimalReleaseVersions.stream()
				.filter(Objects::nonNull)
				.filter(m -> Objects.equals(m.getReleaseVersion(), versionNumber))
				.findFirst()
				.orElse(null);
			i18nVersionFound = minimalReleaseVersionFound != null ? minimalReleaseVersionFound.getI18nVersion() : null;
		}
		return i18nVersionFound;
	}

	/**
	 * Retrieve directory names of the available versions of Weasis installed in
	 * weasis-manager
	 * @param streamPaths Path of the directories
	 * @return Names of the directories
	 */
	@NotNull
	Set<String> retrieveAvailableWeasisManagerPackageVersions(Stream<Path> streamPaths) {
		return streamPaths.filter(Files::isDirectory)
			.map(Path::getFileName)
			.map(Path::toString)
			.collect(Collectors.toSet());
	}

	/**
	 * Load configurations properties in db if not already present
	 * @param streamPaths Path of the directories
	 */
	private void loadConfigurationPropertiesInDb(Stream<Path> streamPaths) {
		// Retrieve default launch_config and target
		LaunchConfigEntity defaultLaunchConfig = launchConfigRepository.findByNameIgnoreCase("default");
		TargetEntity defaultTarget = targetService.retrieveTargetByName("default");
		// Loop on folder paths
		streamPaths.filter(Files::isDirectory).forEach(path -> {
			Set<OverrideConfigEntity> overrideConfigEntities = new HashSet<>();
			PackageVersionEntity packageVersionEntity = retrievePackageVersionEntity(path.getFileName().toString());
			// Needed to be effectively final
			final OverrideConfigEntity[] defaultOverrideConfig = { null };
			try {
				Path configFolderPath = Paths.get(path + PropertiesFileName.PATH_CONF_FOLDER);
				if (Files.exists(configFolderPath)) {
					// Browse content of folder in order to find the default config
					Files.walkFileTree(configFolderPath, configurationDefaultToPersistFileVisitor(defaultLaunchConfig,
							defaultTarget, overrideConfigEntities, packageVersionEntity, defaultOverrideConfig));

					// Browse content of folder in order to find other configs (with
					// default found above)
					Files.walkFileTree(configFolderPath,
							configurationNotDefaultToPersistFileVisitor(defaultTarget,
									overrideConfigEntities, packageVersionEntity, defaultOverrideConfig));
				}
			}
			catch (IOException e) {
				throw new TechnicalException(
						"Issue when load configuration properties in db: %s".formatted(e.getMessage()));
			}
			// Save configuration built in db
			overrideConfigService.saveAll(overrideConfigEntities);
		});
	}

	@NotNull
	private SimpleFileVisitor<Path> configurationDefaultToPersistFileVisitor(LaunchConfigEntity defaultLaunchConfig,
			TargetEntity defaultTarget, Set<OverrideConfigEntity> overrideConfigEntities,
			PackageVersionEntity packageVersionEntity, OverrideConfigEntity[] defaultOverrideConfig) {
		return new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
				determineDefaultConfigurationToPersist(file, packageVersionEntity, defaultLaunchConfig, defaultTarget,
						defaultOverrideConfig, overrideConfigEntities);
				return FileVisitResult.CONTINUE;
			}
		};
	}

	@NotNull
	private SimpleFileVisitor<Path> configurationNotDefaultToPersistFileVisitor(
			TargetEntity defaultTarget, Set<OverrideConfigEntity> overrideConfigEntities,
			PackageVersionEntity packageVersionEntity, OverrideConfigEntity[] defaultOverrideConfig) {
		return new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
				determineNotDefaultConfigurationToPersist(file, packageVersionEntity,
						defaultTarget, defaultOverrideConfig, overrideConfigEntities);
				return FileVisitResult.CONTINUE;
			}
		};
	}

	private void determineDefaultConfigurationToPersist(Path file, PackageVersionEntity packageVersionEntity,
			LaunchConfigEntity defaultLaunchConfig, TargetEntity defaultTarget,
			OverrideConfigEntity[] defaultOverrideConfig, Set<OverrideConfigEntity> overrideConfigEntities) {
		String fileName = file.getFileName().toString();
		if (!Files.isDirectory(file)) {
			try {
				if (Objects.equals(PropertiesFileName.CONFIG_PROPERTIES_FILENAME, fileName)
						&& !overrideConfigService.existOverrideConfigWithVersionConfigTarget(packageVersionEntity,
								defaultLaunchConfig, defaultTarget)) {
					// Read the properties file and fill the entity to save
					// Keep the default config in order to fill the other config (3d,
					// dicomizer, etc..) with default values
					defaultOverrideConfig[0] = extractPropertiesAndBuildConfigToPersist(file, defaultLaunchConfig,
							packageVersionEntity, defaultTarget, null);
					overrideConfigEntities.add(defaultOverrideConfig[0]);

				}
			}
			catch (IOException e) {
				throw new TechnicalException(
						"Issue when load configuration properties in db: %s".formatted(e.getMessage()));
			}
		}
	}

	private void determineNotDefaultConfigurationToPersist(Path file, PackageVersionEntity packageVersionEntity, TargetEntity defaultTarget,
			OverrideConfigEntity[] defaultOverrideConfig, Set<OverrideConfigEntity> overrideConfigEntities) {
		String fileName = file.getFileName().toString();
		if (!Files.isDirectory(file)) {
			try {
				if (fileName.contains(PropertiesFileName.EXT_CONFIG_PATTERN_NAME)
						&& fileName.contains(PropertiesFileName.EXTENSION_PROPERTIES_FILE)) {
					String launchConfigName = fileName.substring(PropertiesFileName.EXT_CONFIG_PATTERN_NAME.length(),
							fileName.indexOf(PropertiesFileName.EXTENSION_PROPERTIES_FILE));
					LaunchConfigEntity launchConfigFound = launchConfigRepository
						.findByNameIgnoreCase(launchConfigName);
					if (launchConfigFound != null
							&& !overrideConfigService.existOverrideConfigWithVersionConfigTarget(packageVersionEntity,
									launchConfigFound, defaultTarget)) {
						// Read the properties file and fill the entity to save
						overrideConfigEntities.add(extractPropertiesAndBuildConfigToPersist(file, launchConfigFound,
								packageVersionEntity, defaultTarget, defaultOverrideConfig[0]));
					}
				}
			}
			catch (IOException e) {
				throw new TechnicalException(
						"Issue when load configuration properties in db: %s".formatted(e.getMessage()));
			}
		}
	}

	private OverrideConfigEntity extractPropertiesAndBuildConfigToPersist(Path file, LaunchConfigEntity launchConfig,
			PackageVersionEntity packageVersion, TargetEntity target, OverrideConfigEntity defaultOverrideConfig)
			throws IOException {
		// Read properties from file
		JavaPropsSchema schema = JavaPropsSchema.emptySchema().withoutPathSeparator();
		OverrideConfigEntity overrideConfigEntity = new JavaPropsMapper().readerFor(OverrideConfigEntity.class)
			.with(schema)
			.readValue(file.toFile());

		// For null values, copy values from default override config
		overrideConfigEntity.replaceNullPropertiesByDefault(defaultOverrideConfig);

		// Create key for new entity to save
		OverrideConfigEntityPK overrideConfigEntityPK = new OverrideConfigEntityPK();
		overrideConfigEntityPK.setPackageVersionId(packageVersion.getId());
		overrideConfigEntityPK.setLaunchConfigId(launchConfig.getId());
		overrideConfigEntityPK.setTargetId(target.getId());
		overrideConfigEntity.setOverrideConfigEntityPK(overrideConfigEntityPK);
		overrideConfigEntity.setPackageVersion(packageVersion);
		overrideConfigEntity.setLaunchConfig(launchConfig);
		overrideConfigEntity.setTarget(target);

		return overrideConfigEntity;
	}

	/**
	 * Read mapping minimal version from existing releases
	 * @return mapping minimal version from existing releases
	 * @throws IOException IOException
	 * @throws URISyntaxException URISyntaxException
	 */
	List<MinimalReleaseVersion> retrieveMinimalReleaseVersions() throws IOException, URISyntaxException {
		ObjectMapper objectMapper = new ObjectMapper().setPropertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE);
		return objectMapper.readValue(Paths.get(weasisManagerResourcesPackagesWeasisMappingMinimalVersionPath).toFile(),
				new TypeReference<>() {
				});
	}

	/**
	 * Retrieve the mapping between the different versions requested and the available
	 * package installed in weasis-manager depending on minimal versions of releases
	 * @param availableWeasisManagerPackageVersions List of available weasis-manager
	 * package versions
	 * @param minimalReleaseVersions Mapping between release and its minimal version
	 * @return mapping between the different versions requested and the available package
	 * installed in weasis-manager depending on minimal versions of releases
	 */
	Map<String, String> determineAvailablePackageVersionMapping(Set<String> availableWeasisManagerPackageVersions,
			List<MinimalReleaseVersion> minimalReleaseVersions) {

		// Retrieve the different qualifiers
		Set<String> qualifiers = retrieveDistinctQualifiers(availableWeasisManagerPackageVersions);

		// Retrieve a map by qualifiers containing a reverse order list of available
		// package installed in weasis-manager
		Map<String, Set<ComparableVersion>> reverseOrderedComparableVersionAvailableMapByQualifier = retrieveReverseOrderedComparableVersionAvailableMapByQualifier(
				availableWeasisManagerPackageVersions, qualifiers);

		// Determine the mapping between the different versions released and the available
		// packages installed in weasis-manager depending on minimal versions of releases
		return retrieveAvailablePackageVersionMapping(minimalReleaseVersions, qualifiers,
				reverseOrderedComparableVersionAvailableMapByQualifier);
	}

	/**
	 * Determine the mapping between the different versions released and the available
	 * packages installed in weasis-manager depending on minimal versions of releases
	 * @param minimalReleaseVersions Mapping between release and its minimal version
	 * @param qualifiers The different qualifiers of packages installed in weasis-manager
	 * @param reverseOrderedComparableVersionAvailableMapByQualifier Map by qualifiers
	 * containing a reverse order list of available package installed in weasis-manager
	 * @return the mapping between the different versions released and the available
	 * packages installed in weasis-manager depending on minimal versions of releases
	 */
	private static Map<String, String> retrieveAvailablePackageVersionMapping(
			List<MinimalReleaseVersion> minimalReleaseVersions, Set<String> qualifiers,
			Map<String, Set<ComparableVersion>> reverseOrderedComparableVersionAvailableMapByQualifier) {
		Map<String, String> availablePackageVersionMapping = new HashMap<>();
		qualifiers.forEach(qualifier -> minimalReleaseVersions
			.forEach(minimalReleaseVersionToEvaluate -> evaluateAvailablePackageVersionMapping(
					reverseOrderedComparableVersionAvailableMapByQualifier, availablePackageVersionMapping, qualifier,
					minimalReleaseVersionToEvaluate, minimalReleaseVersions)));
		return availablePackageVersionMapping;
	}

	/**
	 * Evaluate available package version mapping depending on qualifier and minimal
	 * release version
	 * @param reverseOrderedComparableVersionAvailableMapByQualifier Map by qualifiers
	 * containing a reverse order list of available package installed in weasis-manager
	 * @param availablePackageVersionMapping Available package version map to fill
	 * @param qualifier Qualifier
	 * @param minimalReleaseVersionToEvaluate Minimal release version to evaluate
	 * @param allMinimalReleaseVersions All minimal release versions
	 */
	private static void evaluateAvailablePackageVersionMapping(
			Map<String, Set<ComparableVersion>> reverseOrderedComparableVersionAvailableMapByQualifier,
			Map<String, String> availablePackageVersionMapping, String qualifier,
			MinimalReleaseVersion minimalReleaseVersionToEvaluate,
			List<MinimalReleaseVersion> allMinimalReleaseVersions) {
		// Retrieve the release version
		String releaseVersion = minimalReleaseVersionToEvaluate.getReleaseVersion();

		// Retrieve the major release number of the release version in order to filter the
		// available package
		// by major release number
		String majorReleaseNumber = releaseVersion.substring(0, releaseVersion.indexOf(StringUtil.DOT));

		// Retrieve the minimal version as a ComparableVersion
		ComparableVersion comparableMinimalVersion = new ComparableVersion(
				minimalReleaseVersionToEvaluate.getMinimalVersion());

		// Retrieve the reverse ordered versions for this specific qualifier filtered by
		// major release number
		LinkedHashSet<ComparableVersion> availableVersionsToCompare = reverseOrderedComparableVersionAvailableMapByQualifier
			.get(qualifier)
			.stream()
			.filter(Objects::nonNull)
			.filter(v -> v.toString().contains(StringUtil.DOT))
			.filter(av -> Objects.equals(majorReleaseNumber,
					av.toString().substring(0, av.toString().indexOf(StringUtil.DOT))))
			.collect(Collectors.toCollection(LinkedHashSet::new));

		// Find the latest version installed in weasis-manager above the minimal version
		// of the release
		ComparableVersion comparableVersion = availableVersionsToCompare.stream()
			.filter(Objects::nonNull)
			// Keep available versions above the one requested
			.filter(av -> av.compareTo(comparableMinimalVersion) >= 0)
			// Keep available versions where the minimum version is below the one
			// requested
			.filter(av -> filterOnMinimumVersion(minimalReleaseVersionToEvaluate, allMinimalReleaseVersions, av))
			.findFirst()
			.orElse(null);

		// Fill the map with release version + qualifier installed => version installed
		// found for this specific qualifier
		if (comparableVersion != null) {
			availablePackageVersionMapping.put(releaseVersion + qualifier,
					Objects.equals(qualifier, PackageUtil.NO_QUALIFIER) ? comparableVersion.toString()
							: comparableVersion + qualifier);
		}
		else {
			availablePackageVersionMapping.put(releaseVersion + qualifier, null);
		}
	}

	/**
	 * Filter based on minimum version
	 * @param versionRequested Version requested
	 * @param allMinimalReleaseVersions All minimal release versions
	 * @param versionToCheck Version to check
	 * @return true if the version to check has its minimum version below the one
	 * requested
	 */
	private static boolean filterOnMinimumVersion(MinimalReleaseVersion versionRequested,
			List<MinimalReleaseVersion> allMinimalReleaseVersions, ComparableVersion versionToCheck) {
		// Retrieve MinimalReleaseVersion corresponding to the version to check
		MinimalReleaseVersion versionToFilter = allMinimalReleaseVersions.stream()
			.filter(a -> Objects.equals(versionToCheck.toString(), a.getReleaseVersion()))
			.findFirst()
			.orElse(null);
		if (versionToFilter != null) {
			// Verify the version to check has its minimum version below the one requested
			return new ComparableVersion(versionToFilter.getMinimalVersion())
				.compareTo(new ComparableVersion(versionRequested.getReleaseVersion())) <= 0;
		}
		return false;
	}

	/**
	 * Retrieve a map by qualifiers containing a reverse order list of available package
	 * installed in weasis-manager
	 * @param availableWeasisManagerPackageVersions List of available weasis-manager
	 * package versions installed in weasis-manager
	 * @param qualifiers The different qualifiers of packages installed in weasis-manager
	 * @return map by qualifiers containing a reverse order list of available package
	 * installed in weasis-manager
	 */
	private static Map<String, Set<ComparableVersion>> retrieveReverseOrderedComparableVersionAvailableMapByQualifier(
			Set<String> availableWeasisManagerPackageVersions, Set<String> qualifiers) {
		Map<String, Set<ComparableVersion>> reverseOrderedComparableVersionMapByQualifier = new HashMap<>();
		qualifiers.forEach(qualifier -> {
			Set<ComparableVersion> comparableVersionsAvailableForSpecificQualifierReverseOrder = Objects
				.equals(PackageUtil.NO_QUALIFIER, qualifier)
						// Qualifiers without Hyphen
						? retrieveReverseOrderAvailablePackageVersionWithoutHyphen(
								availableWeasisManagerPackageVersions)
						// Qualifiers with Hyphen
						: retrieveReverseOrderAvailablePackageVersionWithHyphen(availableWeasisManagerPackageVersions,
								qualifier);

			reverseOrderedComparableVersionMapByQualifier.put(qualifier,
					comparableVersionsAvailableForSpecificQualifierReverseOrder);
		});
		return reverseOrderedComparableVersionMapByQualifier;
	}

	/**
	 * Retrieve reverse order available package versions with hyphen containing the
	 * qualifier in parameter
	 * @param availableWeasisManagerPackageVersions List of available weasis-manager *
	 * package versions installed in weasis-manager
	 * @param qualifier Qualifier to evaluate
	 * @return reverse order available package versions with hyphen containing the
	 * qualifier in parameter
	 */
	private static LinkedHashSet<ComparableVersion> retrieveReverseOrderAvailablePackageVersionWithHyphen(
			Set<String> availableWeasisManagerPackageVersions, String qualifier) {
		return availableWeasisManagerPackageVersions.stream()
			.filter(v -> v.contains(qualifier))
			.map(va -> va.substring(0, va.indexOf(qualifier)))
			.map(ComparableVersion::new)
			.sorted(Comparator.reverseOrder())
			.collect(Collectors.toCollection(LinkedHashSet::new));
	}

	/**
	 * Reverse order available package versions without hyphen
	 * @param availableWeasisManagerPackageVersions List of available weasis-manager * *
	 * package versions installed in weasis-manager
	 * @return reverse order available package versions without hyphen
	 */
	private static LinkedHashSet<ComparableVersion> retrieveReverseOrderAvailablePackageVersionWithoutHyphen(
			Set<String> availableWeasisManagerPackageVersions) {
		return availableWeasisManagerPackageVersions.stream()
			.filter(v -> !v.contains(StringUtil.HYPHEN))
			.map(ComparableVersion::new)
			.sorted(Comparator.reverseOrder())
			.collect(Collectors.toCollection(LinkedHashSet::new));
	}

	/**
	 * Retrieve the different qualifiers
	 * @param availableWeasisManagerPackageVersions List of available weasis-manager
	 * package versions installed in weasis-manager
	 * @return the different qualifiers from installed package in weasis-manager
	 */
	private Set<String> retrieveDistinctQualifiers(Set<String> availableWeasisManagerPackageVersions) {
		// Qualifiers with Hyphen
		Set<String> qualifiers = availableWeasisManagerPackageVersions.stream()
			.filter(av -> av.contains(StringUtil.HYPHEN))
			.map(v -> v.substring(v.indexOf(StringUtil.HYPHEN)))
			.collect(Collectors.toSet());

		// No qualifiers
		if (doesExistAvailablePackageWithoutQualifierAndDefaultQualifierNotFilled(
				availableWeasisManagerPackageVersions)) {
			qualifiers.add(PackageUtil.NO_QUALIFIER);
		}

		return qualifiers;
	}

	/**
	 * Check if in the available package installed in weasis-manager, some package are
	 * without qualifier like xx.xx.xx and default package version is null or blank
	 * @param availableWeasisManagerPackageVersions List of available weasis-manager *
	 * package versions installed in weasis-manager
	 * @return true if such kind of package exists and default package version is null or
	 * blank
	 */
	private boolean doesExistAvailablePackageWithoutQualifierAndDefaultQualifierNotFilled(
			Set<String> availableWeasisManagerPackageVersions) {
		return !availableWeasisManagerPackageVersions.stream()
			.filter(av -> !av.contains(StringUtil.HYPHEN))
			.collect(Collectors.toSet())
			.isEmpty() && (defaultPackageVersionQualifier == null || defaultPackageVersionQualifier.isBlank());
	}

	/**
	 * Refresh the cache with the built map
	 * @param availablePackageVersionMapping Map used to refresh the cache
	 */
	private void refreshPackageVersionCache(Map<String, String> availablePackageVersionMapping) {
		availablePackageVersionMapping.keySet().forEach(key -> {
			String value = availablePackageVersionMapping.get(key);
			if (key != null && value != null) {
				// Remove the previous value
				cacheService.removePackageVersion(key);

				// Retrieve the entity corresponding to the value in the DB and set the
				// entity in the cache
				cacheService.putPackageVersion(key, retrievePackageVersionEntity(value));
			}
		});
	}

	/**
	 * Retrieve the entity corresponding to the version in the DB
	 * @param version Version to evaluate
	 * @return entity found
	 */
	private PackageVersionEntity retrievePackageVersionEntity(String version) {
		// Retrieve the entity corresponding to the version in the DB
		String qualifier = version.contains(StringUtil.HYPHEN) ? version.substring(version.indexOf(StringUtil.HYPHEN))
				: null;
		String versionNumber = version.contains(StringUtil.HYPHEN)
				? version.substring(0, version.indexOf(StringUtil.HYPHEN)) : version;
		return packageVersionRepository.findByVersionNumberAndQualifier(versionNumber, qualifier);
	}

}
