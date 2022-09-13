package org.weasis.manager.back.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.WeasisIHESearchCriteria;
import org.weasis.manager.back.model.WeasisSearchCriteria;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.ManifestService;

@Service
@Slf4j
public class ManifestServiceImpl implements ManifestService {

  private final CacheService cacheService;

  @Autowired
  public ManifestServiceImpl(final CacheService cacheService) {
    this.cacheService = cacheService;
  }

  @Override
  @Async
  public void buildManifest(String key, SearchCriteria searchCriteria) {

    // et faire le build du manifest selon le type d instance...
    if(searchCriteria instanceof WeasisIHESearchCriteria){
      buildManifestWithIHESearchCriteria(key, (WeasisIHESearchCriteria) searchCriteria);
    }
    else {
      buildManifestWithoutIHESearchCriteria(key, (WeasisSearchCriteria) searchCriteria);
    }


    // TODO
    // lancement construction du manifest de maniere asynchrone selon search criteria ihe ou pas caster
//    https://www.baeldung.com/spring-async
    // build query => archivelist????????????? todo
    // utilisation de weasis dicom tools pour generer manifest en string et lire par jackson pour transformer en objet
//    cacheService.put(key, Manifest)

  }

  private void buildManifestWithoutIHESearchCriteria(String key, WeasisSearchCriteria searchCriteria) {
    log.debug("Building manifest without IHE search criteria");
    // TODO
  }

  private void buildManifestWithIHESearchCriteria(String key, WeasisIHESearchCriteria searchCriteria) {
    log.debug("Building manifest from IHE search criteria");
    // TODO
  }


}
