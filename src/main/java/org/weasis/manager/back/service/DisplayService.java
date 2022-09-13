package org.weasis.manager.back.service;

import org.weasis.manager.back.model.SearchCriteria;

/**
 * Service used to launch the application Weasis
 */
public interface DisplayService {

  /**
   * Retrieve url which will launch Weasis with the key of the manifest in the cache
   * @param searchCriteria search criteria
   * @return url which will launch Weasis
   */
  String retrieveWeasisLaunchUrl(SearchCriteria searchCriteria);


}
