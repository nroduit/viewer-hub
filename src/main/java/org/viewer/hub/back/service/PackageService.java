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

package org.viewer.hub.back.service;

import org.viewer.hub.back.entity.OverrideConfigEntity;
import org.viewer.hub.back.entity.PackageVersionEntity;
import org.viewer.hub.back.util.PackageEvaluator;
import org.viewer.hub.back.util.VersionFacts;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service managing package versions
 */
public interface PackageService {

	/**
	 * Used to refresh in the cache: - the mapping between the installed Weasis package
	 * versions in Viewer Hub and the version to used when launching Weasis. The mapping
	 * will take the latest available version installed in the Viewer-Hub according to the
	 * minimal release version - update the table package_version if a version is missing
	 * compared to the available packages
	 */
	void refreshAvailablePackageVersion() throws IOException, URISyntaxException;

	/**
	 * Check if we should use json parsing depending on the version number. Starting
	 * version 4.2.0 of Weasis, configuration files are in json instead of properties.
	 * @param packageVersionEntity Package version entity to evaluate
	 * @return true if json parsing should be used
	 */
	boolean shouldUseJsonParsing(PackageVersionEntity packageVersionEntity);

	/**
	 * Retrieve in the cache the package version to use for a Weasis version requested
	 * @param weasisVersionRequested Weasis version requested
	 * @param qualifier Qualifier depending on groups of the user/host
	 * @return package version to use
	 */
	PackageVersionEntity retrieveAvailablePackageVersionToUse(String weasisVersionRequested, String qualifier);

	/**
	 * Choose the package of a client that reports its runtime facts (Weasis 5): the
	 * newest package of the channel and of the major version of the client whose
	 * requirements all hold
	 * @param agent Facts read from the agent string of the client
	 * @param clientModules Runtime modules of the client, null when not reported
	 * @param qualifier Qualifier depending on groups of the user/host
	 * @param failedLauncherSets Beginnings of the digests of the launcher sets that failed
	 * to start on the client (Weasis-Bootstrap-Failed), empty when none did
	 * @return the package to serve, or the rejected candidates with their reasons
	 */
	PackageEvaluator.Selection<PackageVersionEntity> selectPackageVersionByFacts(VersionFacts.Agent agent,
			List<String> clientModules, String qualifier, List<String> failedLauncherSets);

	/**
	 * Depending on the overrideConfig in parameter, remove the folder or config
	 * properties file and update the db for package version and override config table
	 * @param overrideConfigEntity OverrideConfigEntity to delete
	 */
	void deleteResourcePackageVersion(OverrideConfigEntity overrideConfigEntity);

	/**
	 * Upload the zip file containing the different bundles/package of the version to add
	 * @param fileData InputStream corresponding to the zip file to extract
	 * @param versionToUpload Version to upload
	 */
	void handlePackageVersionToUpload(InputStream fileData, String versionToUpload);

	/**
	 * Determine the version to upload: check if the zip file to import has the
	 * appropriate version format in the property weasis.version of the file
	 * config.properties and if yes return the version filled otherwise null
	 * @param fileData InputStream corresponding to the zip file to extract
	 * @return null if incorrect format of the version, otherwise return the version to
	 * upload
	 */
	String checkWeasisNativeVersionToUpload(InputStream fileData);

	/**
	 * Retrieve package version
	 * @param packageVersionId Id to retrieve
	 * @return PackageVersionEntity found
	 */
	PackageVersionEntity retrievePackageVersion(Long packageVersionId);

	/**
	 * Check if the version number already exists and has already been uploaded on the
	 * server
	 * @param version Version to evaluate
	 */
	boolean doesVersionNumberAlreadyExists(String version);

	/**
	 * Retrieve the list of PackageVersion depending on the version number in parameter
	 * @param version Version to evaluate
	 * @return List of PackageVersion found
	 */
	List<PackageVersionEntity> retrievePackageVersionByVersionNumber(String version);

	/**
	 * Check if the import of the package version is coherent: version already installed
	 * or incoherent version compatibility file
	 * @param fileData Import to check
	 * @return true if the import is coherent
	 */
	boolean isImportCoherent(InputStream fileData);

	/**
	 * Delete the file mapping-minimal-version.json in S3
	 */
	void deleteMappingMinimalVersionFile();

	/**
	 * Whether a Weasis 5 package carries its translation packages (bundle-i18n with its
	 * buildNumber.properties), read once per package and build.
	 * @param packageVersionEntity package version
	 * @return true when the client can read the translations from the codebase of the
	 * package
	 */
	boolean hasBundledTranslations(PackageVersionEntity packageVersionEntity);

	/**
	 * The signed base.json of a package, read from S3 and verified with the trusted package
	 * keys when a configuration is served, never taken from the database: the integrity
	 * object and the properties the package was signed with.
	 * @param packageVersionEntity package version
	 * @return the package as signed, its key empty when its signature does not verify; empty
	 * when its base.json cannot be read
	 */
	Optional<SignedPackage> retrieveSignedPackage(PackageVersionEntity packageVersionEntity);

	/**
	 * The base.json of a package as read from S3.
	 * @param keyId id of the trusted key that signed it, empty when not signed by one
	 * @param integrity its integrity object as compact JSON, empty when it has none
	 * @param properties its properties, by code
	 */
	record SignedPackage(String keyId, String integrity, Map<String, String> properties) {

		public boolean isSigned() {
			return keyId != null && !keyId.isEmpty();
		}

	}

}
