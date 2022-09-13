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
   * @return key
   */
  String constructKeyDependingOnSearchParameters(SearchCriteria searchCriteria);


  Manifest put(String key, Manifest manifest);

  Manifest get(String key);

  void remove(String key);

  Collection<Manifest> getAll();

  void removeAll();
}
