package org.weasis.manager.back.service;

import org.weasis.manager.back.model.SearchCriteria;

public interface ManifestService {

  /**
   * Build manifest and set it in the cache
   * @param key Cache key
   * @param searchCriteria Criteria to build the manifest
   */
  void buildManifest(String key, SearchCriteria searchCriteria);



}
