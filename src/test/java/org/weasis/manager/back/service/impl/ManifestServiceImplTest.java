package org.weasis.manager.back.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.ManifestService;

public class ManifestServiceImplTest {


  private final CacheService cacheServiceMock = Mockito.mock(CacheService.class);

  private ManifestService manifestService;

  @BeforeEach
  public void setUp() {
    manifestService = new ManifestServiceImpl(cacheServiceMock);
  }

//  @Test
//  void buildManifestTest(){
//
//    WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
//    WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
//
////    manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria);
//    manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria);
//  }

}
