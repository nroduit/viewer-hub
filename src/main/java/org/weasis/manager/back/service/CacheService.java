package org.weasis.manager.back.service;

import java.util.Collection;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;

/**
 * Use to manage cache
 */
public interface CacheService {

	/**
	 * Determine the key depending on the search criteria in parameters
	 * @param searchCriteria Search criteria
	 * @return key built
	 */
	String constructKeyDependingOnSearchParameters(SearchCriteria searchCriteria);

	/**
	 * Add the key and manifest in the cahche
	 * @param key Key to retrieve the manifest
	 * @param manifest Manifest to add in the cache
	 * @return Manifest set in the cache
	 */
	Manifest put(String key, Manifest manifest);

	/**
	 * Retrieve the manifest depending on the key in parameter
	 * @param key Key to retrieve
	 * @return Manifest found
	 */
	Manifest get(String key);

	/**
	 * Remove the manifest corresponding to the key
	 * @param key Key to retrieve
	 */
	void remove(String key);

	/**
	 * Get all manifests
	 * @return list of manifest found
	 */
	Collection<Manifest> getAll();

	/**
	 * Remove all manifests
	 */
	void removeAll();

}
