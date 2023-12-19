package org.weasis.manager.back.service;

import org.springframework.security.core.Authentication;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;

/**
 * Service managing manifest
 */
public interface ManifestService {

	/**
	 * Build manifest and set it in the cache
	 *
	 * @param key            Cache key
	 * @param searchCriteria Criteria to build the manifest
	 * @param authentication Authentication
	 */
	void buildManifest(String key, SearchCriteria searchCriteria, Authentication authentication);

	/**
	 * Retrieve manifest from the cache
	 * @param key Cache key
	 */
	Manifest retrieveManifest(String key);

}
