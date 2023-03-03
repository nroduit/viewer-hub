package org.weasis.manager.back.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.maven.artifact.versioning.ComparableVersion;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.controller.exception.TechnicalException;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.model.version.MinimalReleaseVersion;
import org.weasis.manager.back.repository.PackageVersionRepository;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.PackageService;
import org.weasis.manager.back.util.PackageUtil;
import org.weasis.manager.back.util.StringUtil;

@Service
public class PackageServiceImpl implements PackageService {

	@Value("${weasis.package.version.default.number}")
	private String defaultPackageVersionNumber;

	@Value("${weasis.package.version.default.qualifier}")
	private String defaultPackageVersionQualifier;

	// Services
	private final CacheService cacheService;

	private final PackageVersionRepository packageVersionRepository;

	/**
	 * Autowired constructor
	 */
	@Autowired
	public PackageServiceImpl(final CacheService cacheService,
			final PackageVersionRepository packageVersionRepository) {
		this.cacheService = cacheService;
		this.packageVersionRepository = packageVersionRepository;
	}

	@Override
	// Every 24h
	@Scheduled(fixedRate = 24 * 60 * 60 * 1000)
	public void refreshAvailablePackageVersionMapping() {
		try (Stream<Path> streamPaths = Files.list(Paths.get(
				Objects.requireNonNull(Thread.currentThread().getContextClassLoader().getResource("weasis-package"))
						.toURI()))) {

			// Retrieve list of available weasis-manager package versions
			Set<String> availableWeasisManagerPackageVersions = retrieveAvailableWeasisManagerPackageVersions(
					streamPaths);

			// Read mapping minimal version from existing releases
			List<MinimalReleaseVersion> minimalReleaseVersions = retrieveMinimalReleaseVersions();

			// Refresh cache
			refreshPackageVersionCache(determineAvailablePackageVersionMapping(availableWeasisManagerPackageVersions,
					minimalReleaseVersions));
		}
		catch (IOException | URISyntaxException e) {
			throw new TechnicalException(
					"Issue when trying to refresh package version mapping: %s".formatted(e.getMessage()));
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
	 * Retrieve directory names of the available versions of Weasis installed in
	 * weasis-manager
	 * @param streamPaths Path of the directories
	 * @return Names of the directories
	 */
	@NotNull
	Set<String> retrieveAvailableWeasisManagerPackageVersions(Stream<Path> streamPaths) {
		return streamPaths.filter(Files::isDirectory).map(Path::getFileName).map(Path::toString)
				.collect(Collectors.toSet());
	}

	/**
	 * Read mapping minimal version from existing releases
	 * @return mapping minimal version from existing releases
	 * @throws IOException IOException
	 * @throws URISyntaxException URISyntaxException
	 */
	List<MinimalReleaseVersion> retrieveMinimalReleaseVersions() throws IOException, URISyntaxException {
		ObjectMapper objectMapper = new ObjectMapper().setPropertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE);
		return objectMapper.readValue(
				Paths.get(Objects.requireNonNull(Thread.currentThread().getContextClassLoader()
						.getResource("weasis-package/mapping-minimal-version.json")).toURI()).toFile(),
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
				.forEach(minimalReleaseVersion -> evaluateAvailablePackageVersionMapping(
						reverseOrderedComparableVersionAvailableMapByQualifier, availablePackageVersionMapping,
						qualifier, minimalReleaseVersion)));
		return availablePackageVersionMapping;
	}

	/**
	 * Evaluate available package version mapping depending on qualifier and minimal
	 * release version
	 * @param reverseOrderedComparableVersionAvailableMapByQualifier Map by qualifiers
	 * containing a reverse order list of available package installed in weasis-manager
	 * @param availablePackageVersionMapping Available package version map to fill
	 * @param qualifier Qualifier
	 * @param minimalReleaseVersion Minimal release version
	 */
	private static void evaluateAvailablePackageVersionMapping(
			Map<String, Set<ComparableVersion>> reverseOrderedComparableVersionAvailableMapByQualifier,
			Map<String, String> availablePackageVersionMapping, String qualifier,
			MinimalReleaseVersion minimalReleaseVersion) {
		// Retrieve the release version
		String releaseVersion = minimalReleaseVersion.getReleaseVersion();

		// Retrieve the major release number of the release version in order to filter the
		// available package
		// by major release number
		String majorReleaseNumber = releaseVersion.substring(0, releaseVersion.indexOf(StringUtil.DOT));

		// Retrieve the minimal version as a ComparableVersion
		ComparableVersion comparableMinimalVersion = new ComparableVersion(minimalReleaseVersion.getMinimalVersion());

		// Retrieve the reverse ordered versions for this specific qualifier filtered by
		// major release number
		LinkedHashSet<ComparableVersion> availableVersionsToCompare = reverseOrderedComparableVersionAvailableMapByQualifier
				.get(qualifier).stream().filter(Objects::nonNull).filter(v -> v.toString().contains(StringUtil.DOT))
				.filter(av -> Objects.equals(majorReleaseNumber,
						av.toString().substring(0, av.toString().indexOf(StringUtil.DOT))))
				.collect(Collectors.toCollection(LinkedHashSet::new));

		// Find the latest version installed in weasis-manager above the minimal version
		// of the release
		ComparableVersion comparableVersion = availableVersionsToCompare.stream()
				.filter(av -> av.compareTo(comparableMinimalVersion) > 0).findFirst().orElse(null);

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
							: retrieveReverseOrderAvailablePackageVersionWithHyphen(
									availableWeasisManagerPackageVersions, qualifier);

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
		return availableWeasisManagerPackageVersions.stream().filter(v -> v.contains(qualifier))
				.map(va -> va.substring(0, va.indexOf(qualifier))).map(ComparableVersion::new)
				.sorted(Comparator.reverseOrder()).collect(Collectors.toCollection(LinkedHashSet::new));
	}

	/**
	 * Reverse order available package versions without hyphen
	 * @param availableWeasisManagerPackageVersions List of available weasis-manager * *
	 * package versions installed in weasis-manager
	 * @return reverse order available package versions without hyphen
	 */
	private static LinkedHashSet<ComparableVersion> retrieveReverseOrderAvailablePackageVersionWithoutHyphen(
			Set<String> availableWeasisManagerPackageVersions) {
		return availableWeasisManagerPackageVersions.stream().filter(v -> !v.contains(StringUtil.HYPHEN))
				.map(ComparableVersion::new).sorted(Comparator.reverseOrder())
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
				.filter(av -> av.contains(StringUtil.HYPHEN)).map(v -> v.substring(v.indexOf(StringUtil.HYPHEN)))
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
		return !availableWeasisManagerPackageVersions.stream().filter(av -> !av.contains(StringUtil.HYPHEN))
				.collect(Collectors.toSet()).isEmpty()
				&& (defaultPackageVersionQualifier == null || defaultPackageVersionQualifier.isBlank());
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
				// Retrieve the entity corresponding to the value in the DB
				String qualifier = value.contains(StringUtil.HYPHEN) ? value.substring(value.indexOf(StringUtil.HYPHEN))
						: null;
				String version = value.contains(StringUtil.HYPHEN)
						? value.substring(0, value.indexOf(StringUtil.HYPHEN)) : value;
				// Retrieve the entity corresponding to the value in the DB and set the
				// entity in the cache
				cacheService.putPackageVersion(key,
						packageVersionRepository.findByVersionNumberAndQualifier(version, qualifier));
			}
		});
	}

}
