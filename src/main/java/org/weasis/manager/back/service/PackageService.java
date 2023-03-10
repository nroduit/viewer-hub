package org.weasis.manager.back.service;

import java.io.IOException;
import java.net.URISyntaxException;
import org.weasis.manager.back.entity.PackageVersionEntity;

/**
 * Service managing package versions
 */
public interface PackageService {

	/**
	 * Used to refresh in the cache:
	 * - the mapping between the installed Weasis package  versions in the weasis manager and the
	 * version to used when launching Weasis. The mapping will take the latest available version
	 * installed in the weasis-manager according to the minimal release version
	 * - update the table package_version if a version is missing compared to the available packages
	 */
	void refreshAvailablePackageVersion() throws IOException, URISyntaxException;

	/**
	 * Retrieve in the cache the package version to use for a Weasis version requested
	 * @param weasisVersionRequested Weasis version requested
	 * @param qualifier Qualifier depending on groups of the user/host
	 * @return package version to use
	 */
	PackageVersionEntity retrieveAvailablePackageVersionToUse(String weasisVersionRequested, String qualifier);

}
