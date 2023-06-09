package org.weasis.manager.back.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.dataformat.javaprop.JavaPropsMapper;
import com.fasterxml.jackson.dataformat.javaprop.JavaPropsSchema;
import org.apache.maven.artifact.versioning.ComparableVersion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.constant.PropertiesFileName;
import org.weasis.manager.back.controller.exception.TechnicalException;
import org.weasis.manager.back.entity.*;
import org.weasis.manager.back.enums.LaunchConfigType;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.model.version.MinimalReleaseVersion;
import org.weasis.manager.back.repository.LaunchConfigRepository;
import org.weasis.manager.back.repository.PackageVersionRepository;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.OverrideConfigService;
import org.weasis.manager.back.service.PackageService;
import org.weasis.manager.back.service.TargetService;
import org.weasis.manager.back.util.PackageUtil;
import org.weasis.manager.back.util.StringUtil;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static org.weasis.manager.back.constant.PropertiesFileName.*;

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
		// Check if the volume has a weasis folder + weasis/i18n + weasis/package in the
		// resources package. If not existing create them
		checkWeasisPackagesFoldersExistInVolumeOtherwiseCreateThem();

		// Check if json file containing the mapping of minimal versions is present
		if (doesMappingMinimalVersionFileExists()) {
			try (Stream<Path> streamPaths = Files.list(Paths.get(weasisManagerResourcesPackagesWeasisPackagePath))) {
				// Retrieve list of available weasis-manager package versions
				Set<String> availableWeasisManagerPackageVersions = retrieveAvailableWeasisManagerPackageVersions(
						streamPaths);

				// Read mapping minimal version from existing releases
				List<MinimalReleaseVersion> minimalReleaseVersions = retrieveMinimalReleaseVersions(
						Paths.get(weasisManagerResourcesPackagesWeasisMappingMinimalVersionPath));

				// Check if a package version is missing in DB and add it if necessary
				refreshPackageVersionInDb(availableWeasisManagerPackageVersions, minimalReleaseVersions);

				// Refresh cache
				refreshPackageVersionCache(determineAvailablePackageVersionMapping(
						availableWeasisManagerPackageVersions, minimalReleaseVersions));
			}
			catch (IOException e) {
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

	@Override
	public void handlePackageVersionToUpload(InputStream fileData, String versionToUpload) {
		if (versionToUpload != null && !versionToUpload.isBlank()) {
			// Create output directory where the zip file will be uploaded
			Path outDir = Paths.get(weasisManagerResourcesPackagesWeasisPackagePath).resolve(versionToUpload);
			if (!Files.exists(outDir)) {
				createDirectories(outDir);
			}

			// Create an outputStream in order to duplicate InputStream
			ByteArrayOutputStream baos = copyInputStreamToOutputStream(fileData);

			// Create only folder structure
			createFolderStructureForPackageFileToUpload(new ByteArrayInputStream(baos.toByteArray()), outDir);

			// Upload files in folders
			extractPackageFilesToUploadInFolderStructure(new ByteArrayInputStream(baos.toByteArray()), outDir);

			// Check if mapping-minimal-version.json should be overridden: if yes replace
			// it with the new version at the root level of the package to import
			compareReplaceMappingMinimalVersion(outDir);

			// Zip resources folder and set the zipped file at the root level of the
			// package folder
			zipResourcesFolderToRootPackageFolder(outDir);

			// Update db based on new files added in package
			refreshAvailablePackageVersion();
		}
	}

	/**
	 * Check if mapping-minimal-version.json should be overridden: if yes replace // it
	 * with the new version at the root level of the package to import
	 * @param outDir Output directory
	 */
	private void compareReplaceMappingMinimalVersion(Path outDir) {
		// File to import
		Path toImportFilePath = outDir.resolve(CONF_FOLDER_NAME).resolve(VERSION_COMPATIBILITY_FILE_NAME);
		// Existing file
		Path existingFilePath = Paths.get(weasisManagerResourcesPackagesWeasisMappingMinimalVersionPath);

		// Check if file mapping-minimal-version.json already exists
		if (doesMappingMinimalVersionFileExists()) {
			// If yes compare the existing file with the file to import
			// Read mapping minimal version from file to import and get max release
			// version
			ComparableVersion maxVersionToImport = retrieveMaxReleaseVersion(toImportFilePath);
			// Read mapping minimal version from existing file and get max release version
			ComparableVersion maxVersionExisting = retrieveMaxReleaseVersion(existingFilePath);

			// If max release version is the file to import: replace the previous file
			if (maxVersionToImport != null && maxVersionExisting != null
					&& maxVersionToImport.compareTo(maxVersionExisting) > 0) {
				// Replace file
				copyFileFromTo(toImportFilePath, existingFilePath, REPLACE_EXISTING);
			}
		}
		else {
			// Copy directly the file in the resources package folder
			copyFileFromTo(toImportFilePath, existingFilePath, REPLACE_EXISTING);
		}
	}

	/**
	 * Retrieve max release version from file path in parameter
	 * @param mappingMinimalVersionFilePath Path of the file mapping minimal version
	 * @return Comparable version
	 */
	@Nullable
	private ComparableVersion retrieveMaxReleaseVersion(Path mappingMinimalVersionFilePath) {
		return retrieveMinimalReleaseVersions(mappingMinimalVersionFilePath).stream()
			.map(MinimalReleaseVersion::getReleaseVersion)
			.map(ComparableVersion::new)
			.max(Comparator.naturalOrder())
			.orElse(null);
	}

	/**
	 * Copy file from source to destination
	 * @param sourcePath Source path
	 * @param destinationPath Destination path
	 * @param copyOption Option used for copy
	 */
	private static void copyFileFromTo(Path sourcePath, Path destinationPath, StandardCopyOption copyOption) {
		try {
			Files.copy(sourcePath, destinationPath, copyOption);
		}
		catch (IOException e) {
			throw new TechnicalException("Issue when copying file from %s to %s:%s".formatted(sourcePath.toString(),
					destinationPath.toString(), e.getMessage()));
		}
	}

	/**
	 * Zip resources folder from volume and set the zipped file at the root of the package
	 * to import
	 */
	private void zipResourcesFolderToRootPackageFolder(Path outDir) {
		Path zipFileOutPath = outDir.resolve(RESOURCES_ZIP_FILE_NAME);
		Path sourceFolderPath = outDir.resolve(RESOURCES_FOLDER_NAME);

		try (FileOutputStream fos = new FileOutputStream(zipFileOutPath.toFile());
				ZipOutputStream zos = new ZipOutputStream(fos)) {
			Files.walkFileTree(sourceFolderPath, new SimpleFileVisitor<>() {
				@Override
				public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
					zos.putNextEntry(new ZipEntry(sourceFolderPath.relativize(file).toString()));
					Files.copy(file, zos);
					zos.closeEntry();
					return FileVisitResult.CONTINUE;
				}
			});
		}
		catch (IOException e) {
			throw new TechnicalException("Issue when zipping resources folder:%s".formatted(e.getMessage()));
		}

	}

	@Override
	public void handleI18nVersionToUpload(InputStream fileData, String fileName) {
		// Create output directory where the zip file will be uploaded
		String folderName = fileName.substring(I18N_PATTERN_NAME.length(), fileName.indexOf(ZIP_EXTENSION));

		Path outDir = Paths.get(weasisManagerResourcesPackagesWeasisI18nPath).resolve(folderName);
		if (!Files.exists(outDir)) {
			createDirectories(outDir);
		}

		// Create an outputStream in order to duplicate InputStream
		ByteArrayOutputStream baos = copyInputStreamToOutputStream(fileData);

		// Create only folder structure
		createFolderStructureForI18nFileToUpload(new ByteArrayInputStream(baos.toByteArray()), outDir);

		// Upload files in folders
		extractI18nFilesToUploadInFolderStructure(new ByteArrayInputStream(baos.toByteArray()), outDir);

	}

	/**
	 * Upload i18n files in folders
	 * @param fileData Files
	 * @param outDir Output directory
	 */
	private void extractI18nFilesToUploadInFolderStructure(ByteArrayInputStream fileData, Path outDir) {
		byte[] buffer = new byte[2048];
		try (ZipInputStream zis = new ZipInputStream(fileData)) {
			ZipEntry ze;
			while ((ze = zis.getNextEntry()) != null) {
				Path filePath = outDir.resolve(ze.getName());
				if (!ze.isDirectory()) {
					// Copy file from zip to volume
					extractZippedFileToDestination(buffer, zis, filePath);
				}
			}
		}
		catch (IOException e) {
			throw new TechnicalException("Issue when uploading i18n version:%s".formatted(e.getMessage()));
		}
	}

	/**
	 * Create only folder structure for i18n upload
	 * @param fileData Files
	 * @param outDir Output directory
	 */
	private void createFolderStructureForI18nFileToUpload(ByteArrayInputStream fileData, Path outDir) {
		try (ZipInputStream zis = new ZipInputStream(fileData)) {
			ZipEntry ze;
			while ((ze = zis.getNextEntry()) != null) {
				Path filePath = outDir.resolve(ze.getName());
				if (!Files.exists(filePath) && ze.isDirectory()) {
					// Case directory not existing in volume: create it
					createDirectories(filePath);
				}
			}
		}
		catch (IOException e) {
			throw new TechnicalException("Issue when uploading i18n version:%s".formatted(e.getMessage()));
		}
	}

	/**
	 * Create an outputStream in order to duplicate InputStream
	 * @param inputStream InputStream
	 * @return ByteArrayOutputStream
	 */
	@NotNull
	private static ByteArrayOutputStream copyInputStreamToOutputStream(InputStream inputStream) {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		try {
			inputStream.transferTo(baos);
		}
		catch (IOException e) {
			throw new TechnicalException("Issue when copying InputStream:" + e.getMessage());
		}
		return baos;
	}

	/**
	 * Upload package files in folders
	 * @param fileData Files
	 * @param outDir Output directory
	 */
	private void extractPackageFilesToUploadInFolderStructure(InputStream fileData, Path outDir) {
		byte[] buffer = new byte[2048];
		try (ZipInputStream zis = new ZipInputStream(fileData)) {
			ZipEntry ze;
			while ((ze = zis.getNextEntry()) != null) {
				if (ze.getName().contains(BIN_DIST_WEASIS_PATH)
						&& !Objects.equals(ze.getName(), BIN_DIST_WEASIS_PATH)) {

					// Remove bin-dist/weasis/ from destination path
					Path filePath = outDir.resolve(ze.getName().substring(BIN_DIST_WEASIS_PATH.length()));
					if (!ze.isDirectory()) {
						// Copy file from zip to volume
						extractZippedFileToDestination(buffer, zis, filePath);
					}
				}
			}
		}
		catch (IOException e) {
			throw new TechnicalException("Issue when uploading package version:%s".formatted(e.getMessage()));
		}
	}

	/**
	 * Copy file from zip to volume
	 * @param buffer Buffer
	 * @param zis ZipInputStream
	 * @param outputFilePath Path
	 * @throws IOException IOException
	 */
	private static void extractZippedFileToDestination(byte[] buffer, ZipInputStream zis, Path outputFilePath)
			throws IOException {
		try (FileOutputStream fos = new FileOutputStream(outputFilePath.toFile());
				BufferedOutputStream bos = new BufferedOutputStream(fos, buffer.length)) {
			int len;
			while ((len = zis.read(buffer)) > 0) {
				bos.write(buffer, 0, len);
			}
		}
	}

	/**
	 * Create only folder structure for package upload
	 * @param fileData Files
	 * @param outDir Output directory
	 */
	private void createFolderStructureForPackageFileToUpload(InputStream fileData, Path outDir) {
		try (ZipInputStream zis = new ZipInputStream(fileData)) {
			ZipEntry ze;
			while ((ze = zis.getNextEntry()) != null) {
				if (ze.getName().contains(BIN_DIST_WEASIS_PATH)
						&& !Objects.equals(ze.getName(), BIN_DIST_WEASIS_PATH)) {
					Path filePath = outDir.resolve(ze.getName().substring(BIN_DIST_WEASIS_PATH.length()));

					if (!Files.exists(filePath) && ze.isDirectory()) {
						// Case directory not existing in volume: create it
						createDirectories(filePath);
					}
				}
			}
		}
		catch (IOException e) {
			throw new TechnicalException("Issue when uploading package version:%s".formatted(e.getMessage()));
		}
	}

	/**
	 * Create directories corresponding to the path in parameter
	 * @param path Path to evaluate
	 */
	private static void createDirectories(Path path) {
		try {
			Files.createDirectories(path);
		}
		catch (IOException e) {
			throw new TechnicalException(
					"Issue when creating directories %s in volume: %s".formatted(path.getFileName(), e.getMessage()));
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

	/**
	 * Check that weasis folder + weasis/i18n + weasis/package exist in the package
	 * resources folder in the volume otherwise create them
	 */
	private void checkWeasisPackagesFoldersExistInVolumeOtherwiseCreateThem() {
		// Package
		Path pathPackage = Paths.get(weasisManagerResourcesPackagesWeasisPackagePath);
		if (!(Files.exists(pathPackage) && Files.isDirectory(pathPackage))) {
			createDirectories(pathPackage);
		}
		// I18n
		Path pathI18n = Paths.get(weasisManagerResourcesPackagesWeasisI18nPath);
		if (!(Files.exists(pathI18n) && Files.isDirectory(pathI18n))) {
			createDirectories(pathI18n);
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

	@Override
	public void deleteResourcePackageVersion(OverrideConfigEntity overrideConfigEntity) {
		if (overrideConfigEntity != null && overrideConfigEntity.getPackageVersion() != null
				&& overrideConfigEntity.getLaunchConfig() != null && overrideConfigEntity.getTarget() != null) {
			// Update OverrideConfig table
			deleteResourceInDbOverrideConfig(overrideConfigEntity);

			// Update PackageVersion table
			deleteResourceInDbPackageVersion(overrideConfigEntity);

			// Volume
			deleteResourcePackageVersionInVolume(overrideConfigEntity);
		}
	}

	/**
	 * Delete package version in db only if launch config default and target default
	 * @param overrideConfigEntity OverrideConfig to evaluate
	 */
	private void deleteResourceInDbPackageVersion(OverrideConfigEntity overrideConfigEntity) {
		if (Objects.equals(overrideConfigEntity.getLaunchConfig().getName(), LaunchConfigType.DEFAULT.getCode())
				&& Objects.equals(overrideConfigEntity.getTarget().getType(), TargetType.DEFAULT)) {
			packageVersionRepository.delete(overrideConfigEntity.getPackageVersion());
		}
	}

	/**
	 * Delete OverrideConfig entities: <br/>
	 * - if launch config default and target default: delete all override config entities
	 * corresponding to the package version of the overrride config entity selected <br/>
	 * - if target default : delete all override config entities corresponding to the
	 * package version and the launch config of the overrride config entity selected <br/>
	 * - otherwise delete the override config selected
	 * @param overrideConfigEntity to evaluate
	 */
	private void deleteResourceInDbOverrideConfig(OverrideConfigEntity overrideConfigEntity) {
		// Case delete all the OverrideConfig corresponding to this package version (ex:
		// 4.1.0-SNAPSHOT) if launch config default and group is default
		if (Objects.equals(overrideConfigEntity.getLaunchConfig().getName(), LaunchConfigType.DEFAULT.getCode())
				&& Objects.equals(overrideConfigEntity.getTarget().getType(), TargetType.DEFAULT)) {
			overrideConfigService
				.deleteAllOverrideConfigEntitiesByPackageVersion(overrideConfigEntity.getPackageVersion());
		}
		else if (Objects.equals(overrideConfigEntity.getTarget().getType(), TargetType.DEFAULT)) {
			// Case delete all the OverrideConfigs corresponding to this package version
			// and to the launch config (ex 3d..) of this overrideConfig for all targets
			overrideConfigService.deleteAllOverrideConfigEntitiesByPackageVersionAndLaunchConfig(
					overrideConfigEntity.getPackageVersion(), overrideConfigEntity.getLaunchConfig());
		}
		else {
			// Delete only the OverrideConfig selected
			overrideConfigService.deleteOverrideConfigEntity(overrideConfigEntity);
		}
	}

	/**
	 * Delete in the volume the folder or config properties file
	 * @param overrideConfigEntity to evaluate
	 */
	private void deleteResourcePackageVersionInVolume(OverrideConfigEntity overrideConfigEntity) {
		// Case delete the entire package version folder if launch config default and
		// group is default
		if (Objects.equals(overrideConfigEntity.getLaunchConfig().getName(), LaunchConfigType.DEFAULT.getCode())
				&& Objects.equals(overrideConfigEntity.getTarget().getType(), TargetType.DEFAULT)) {
			deleteFromVolume("%s/%s%s".formatted(weasisManagerResourcesPackagesWeasisPackagePath,
					overrideConfigEntity.getPackageVersion().getVersionNumber(),
					overrideConfigEntity.getPackageVersion().getQualifier() == null ? StringUtil.EMPTY_STRING
							: overrideConfigEntity.getPackageVersion().getQualifier()));
		}
		// Case delete only the config version selected (properties file) only if the
		// group is default
		else if (Objects.equals(overrideConfigEntity.getTarget().getType(), TargetType.DEFAULT)) {
			deleteFromVolume("%s/%s%s%s/%s%s%s".formatted(weasisManagerResourcesPackagesWeasisPackagePath,
					overrideConfigEntity.getPackageVersion().getVersionNumber(),
					overrideConfigEntity.getPackageVersion().getQualifier() == null ? StringUtil.EMPTY_STRING
							: overrideConfigEntity.getPackageVersion().getQualifier(),
					PropertiesFileName.PATH_CONF_FOLDER, PropertiesFileName.EXT_PATTERN_NAME,
					overrideConfigEntity.getLaunchConfig().getName(), PropertiesFileName.EXTENSION_PROPERTIES_FILE));
		}
	}

	/**
	 * Delete in the volume the path in parameter
	 * @param pathToDelete Path to delete
	 */
	private void deleteFromVolume(String pathToDelete) {
		try (Stream<Path> pathsToDelete = Files.walk(Paths.get(pathToDelete))) {
			pathsToDelete.sorted(Comparator.reverseOrder()).forEach(path -> {
				try {
					Files.delete(path);
				}
				catch (IOException e) {
					throw new TechnicalException("Issue when deleting the path %s in the volume: %s"
						.formatted(pathToDelete, e.getMessage()));
				}
			});
		}
		catch (IOException e) {
			throw new TechnicalException(
					"Issue when deleting the path %s in the volume: %s".formatted(pathToDelete, e.getMessage()));
		}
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
		LaunchConfigEntity defaultLaunchConfig = launchConfigRepository
			.findByNameIgnoreCase(LaunchConfigType.DEFAULT.getCode());
		TargetEntity defaultTarget = targetService.retrieveTargetByName(TargetType.DEFAULT.getCode());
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
					Files.walkFileTree(configFolderPath, configurationNotDefaultToPersistFileVisitor(defaultTarget,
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

	/**
	 * File visitor for default properties files
	 * @param defaultLaunchConfig Default LaunchConfigEntity
	 * @param defaultTarget Default target
	 * @param overrideConfigEntities List of OverrideConfigEntity to persist
	 * @param packageVersionEntity PackageVersionEntity
	 * @param defaultOverrideConfig Default OverrideConfigEntity
	 * @return SimpleFileVisitor<Path>
	 */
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

	/**
	 * File visitor for not default properties files
	 * @param defaultTarget Default target
	 * @param overrideConfigEntities List of OverrideConfigEntity to persiste
	 * @param packageVersionEntity PackageVersionEntity
	 * @param defaultOverrideConfig Default OverrideConfigEntity
	 * @return SimpleFileVisitor<Path>
	 */
	@NotNull
	private SimpleFileVisitor<Path> configurationNotDefaultToPersistFileVisitor(TargetEntity defaultTarget,
			Set<OverrideConfigEntity> overrideConfigEntities, PackageVersionEntity packageVersionEntity,
			OverrideConfigEntity[] defaultOverrideConfig) {
		return new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
				determineNotDefaultConfigurationToPersist(file, packageVersionEntity, defaultTarget,
						defaultOverrideConfig, overrideConfigEntities);
				return FileVisitResult.CONTINUE;
			}
		};
	}

	/**
	 * Manage the default configuration properties file (config.properties) Extract the
	 * properties and transform them in OverrideConfigEntity
	 * @param filePath Path of the file to evaluate in order to know the launch_config
	 * associated
	 * @param packageVersionEntity PackageVersionEntity to evaluate
	 * @param defaultLaunchConfig LaunchConfigEntity to evaluate
	 * @param defaultTarget Default target
	 * @param defaultOverrideConfig OverrideConfigEntity which corresponds to the default
	 * @param overrideConfigEntities List of OverrideConfigEntity to persist
	 */
	private void determineDefaultConfigurationToPersist(Path filePath, PackageVersionEntity packageVersionEntity,
			LaunchConfigEntity defaultLaunchConfig, TargetEntity defaultTarget,
			OverrideConfigEntity[] defaultOverrideConfig, Set<OverrideConfigEntity> overrideConfigEntities) {
		String fileName = filePath.getFileName().toString();
		if (!Files.isDirectory(filePath)) {
			try {
				if (Objects.equals(PropertiesFileName.CONFIG_PROPERTIES_FILENAME, fileName)
						&& !overrideConfigService.existOverrideConfigWithVersionConfigTarget(packageVersionEntity,
								defaultLaunchConfig, defaultTarget)) {
					// Read the properties file and fill the entity to save
					// Keep the default config in order to fill the other config (3d,
					// dicomizer, etc..) with default values
					defaultOverrideConfig[0] = extractPropertiesAndBuildConfigToPersist(filePath, defaultLaunchConfig,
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

	/**
	 * Manage others configuration properties files (ex: ext-dicomizer.properties,
	 * ext-3d.properties) Extract the properties and transform them in
	 * OverrideConfigEntity
	 * @param filePath Path of the file to evaluate in order to know the launch_config
	 * associated
	 * @param packageVersionEntity PackageVersionEntity to evaluate
	 * @param defaultTarget Default target
	 * @param defaultOverrideConfig OverrideConfigEntity which corresponds to the default
	 * @param overrideConfigEntities List of OverrideConfigEntity to persist
	 */
	private void determineNotDefaultConfigurationToPersist(Path filePath, PackageVersionEntity packageVersionEntity,
			TargetEntity defaultTarget, OverrideConfigEntity[] defaultOverrideConfig,
			Set<OverrideConfigEntity> overrideConfigEntities) {
		String fileName = filePath.getFileName().toString();
		if (!Files.isDirectory(filePath)) {
			try {
				if (fileName.contains(PropertiesFileName.EXT_PATTERN_NAME)
						&& fileName.contains(PropertiesFileName.EXTENSION_PROPERTIES_FILE)
						&& !Objects.equals(fileName, EXT_CONFIG_PROPERTIES_FILENAME)) {
					String launchConfigName = fileName.substring(PropertiesFileName.EXT_PATTERN_NAME.length(),
							fileName.indexOf(PropertiesFileName.EXTENSION_PROPERTIES_FILE));
					LaunchConfigEntity launchConfigFound = launchConfigRepository
						.findByNameIgnoreCase(launchConfigName);
					if (launchConfigFound != null
							&& !overrideConfigService.existOverrideConfigWithVersionConfigTarget(packageVersionEntity,
									launchConfigFound, defaultTarget)) {
						// Read the properties file and fill the entity to save
						overrideConfigEntities.add(extractPropertiesAndBuildConfigToPersist(filePath, launchConfigFound,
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

	/**
	 * Extract properties from file path and build OverrideConfigEntity to persist
	 * @param filePath Path of the file to load
	 * @param launchConfig LaunchConfigEntity to evaluate
	 * @param packageVersion PackageVersionEntity to evaluate
	 * @param target TargetEntity to evaluate
	 * @param defaultOverrideConfig OverrideConfigEntity which corresponds to the default
	 * @return OverrideConfigEntity to persist
	 * @throws IOException IOException
	 */
	private OverrideConfigEntity extractPropertiesAndBuildConfigToPersist(Path filePath,
			LaunchConfigEntity launchConfig, PackageVersionEntity packageVersion, TargetEntity target,
			OverrideConfigEntity defaultOverrideConfig) throws IOException {
		// Read properties from file
		JavaPropsSchema schema = JavaPropsSchema.emptySchema().withoutPathSeparator();
		OverrideConfigEntity overrideConfigEntity = new JavaPropsMapper().readerFor(OverrideConfigEntity.class)
			.with(schema)
			.readValue(filePath.toFile());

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
	 */
	List<MinimalReleaseVersion> retrieveMinimalReleaseVersions(Path minimalReleaseVersionsPath) {
		try {
			ObjectMapper objectMapper = new ObjectMapper()
				.setPropertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE);
			return objectMapper.readValue(minimalReleaseVersionsPath.toFile(), new TypeReference<>() {
			});
		}
		catch (IOException e) {
			throw new TechnicalException("Issue when trying to retrieve minimal release versions from file %s: %s"
				.formatted(minimalReleaseVersionsPath.toString(), e.getMessage()));
		}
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
		// available package by major release number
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
