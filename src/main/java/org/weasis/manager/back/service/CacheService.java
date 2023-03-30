package org.weasis.manager.back.service;

import java.util.Collection;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;

/**
 * Use to manage cache
 */
public interface CacheService {

	// ================= Manifest ====================

	/**
	 * Determine the key depending on the search criteria in parameters
	 * @param searchCriteria Search criteria
	 * @return key built
	 */
	String constructManifestKeyDependingOnSearchParameters(SearchCriteria searchCriteria);

	/**
	 * Add the key and manifest in the cache
	 * @param key Key to retrieve the manifest
	 * @param manifest Manifest to add in the cache
	 * @return Manifest set in the cache
	 */
	Manifest putManifest(String key, Manifest manifest);

	/**
	 * Retrieve the manifest depending on the key in parameter
	 * @param key Key to retrieve
	 * @return Manifest found
	 */
	Manifest getManifest(String key);

	/**
	 * Remove the manifest corresponding to the key
	 * @param key Key to retrieve
	 */
	void removeManifest(String key);

	/**
	 * Get all manifests
	 * @return list of manifest found
	 */
	Collection<Manifest> getAllManifest();

	/**
	 * Remove all manifests
	 */
	void removeAllManifest();

	// ================= Package Version ====================

	/**
	 * Add the key and package version in the cache
	 * @param versionRequested Key which represents the version requested
	 * @param versionToUse Version to add in the cache
	 * @return Package version set in the cache
	 */
	PackageVersionEntity putPackageVersion(String versionRequested, PackageVersionEntity versionToUse);

	/**
	 * Retrieve the package version depending on the package version requested in
	 * parameter
	 * @param versionRequested Key to retrieve
	 * @return package version found
	 */
	PackageVersionEntity getPackageVersion(String versionRequested);

	/**
	 * Remove the package version corresponding to the key
	 * @param versionRequested Key to retrieve
	 */
	void removePackageVersion(String versionRequested);

	/**
	 * Get all package version
	 * @return list of package version found
	 */
	Collection<PackageVersionEntity> getAllPackageVersion();

	/**
	 * Remove all package version
	 */
	void removeAllPackageVersion();

	// ================= Felix Weasis Configuration Properties ====================

	// /**
	// * Determine the key depending on the search criteria in parameters
	// * @param packageVersionId PackageVersionId
	// * @param launchConfigId LaunchConfigId
	// * @param groupId GroupId
	// * @return key built "package version id"-"launch config id"-"group id".
	// * If group id null => key: "package version id"-"launch config id"
	// * If group id and launch config id null => key: "package version id"
	// */
	// String constructConfigurationPropertiesKey(Long packageVersionId,
	// Long launchConfigId, Long groupId);
	//
	// /**
	// *
	// * /** Add the key and Felix Weasis Configuration Properties in the cache
	// * @param key Key which represents "package version id"-"launch config id"-"group
	// id"
	// * => 1-1-1
	// * @param felixWeasisConfigProperties Felix Weasis Configuration Properties to add
	// in
	// * the cache
	// * @return Felix Weasis Configuration Properties set in the cache
	// */
	// FelixWeasisConfigProperties putFelixWeasisConfigProperties(String key,
	// FelixWeasisConfigProperties felixWeasisConfigProperties);
	//
	// /**
	// * Retrieve the Felix Weasis Configuration Properties depending on the key requested
	// * in parameter
	// * @param key Key which represents "package version id"-"launch config id"-"group
	// id"
	// * => 1-1-1
	// * @return Felix Weasis Configuration Properties found
	// */
	// FelixWeasisConfigProperties getFelixWeasisConfigProperties(String key);
	//
	// /**
	// * Remove the Felix Weasis Configuration Properties corresponding to the key
	// * @param key Key which represents "package version id"-"launch config id"-"group
	// id"
	// * => 1-1-1
	// */
	// void removeFelixWeasisConfigProperties(String key);
	//
	// /**
	// * Get all Felix Weasis Configuration Properties
	// * @return list of Felix Weasis Configuration Properties found
	// */
	// Collection<FelixWeasisConfigProperties> getAllFelixWeasisConfigProperties();
	//
	// /**
	// * Remove all Felix Weasis Configuration Properties
	// */
	// void removeAllFelixWeasisConfigProperties();

}
