package org.weasis.manager.back.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.DisplayService;
import org.weasis.manager.back.service.ManifestService;

@ExtendWith(MockitoExtension.class)
@Slf4j
class DisplayServiceImplTest {

	private final CacheService cacheServiceMock = Mockito.mock(CacheService.class);

	private final ManifestService manifestServiceMock = Mockito.mock(ManifestService.class);

	private DisplayService displayService;

	@BeforeEach
	public void setUp() {

		displayService = new DisplayServiceImpl(cacheServiceMock, manifestServiceMock);
	}

	// @Test
	// void test() {

	// WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
	// WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
	// log.info("1"+weasisSearchCriteria.hashCode());
	// log.info("2"+weasisIHESearchCriteria.hashCode());
	// SearchCriteria searchCriteria = (SearchCriteria) weasisIHESearchCriteria;
	// log.info("3"+searchCriteria.hashCode());

	// log.info(displayService.retrieveWeasisLaunchUrl(weasisSearchCriteria));
	//
	// WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
	//
	// log.info(weasisIHESearchCriteria.toString());
	// weasisIHESearchCriteria.setDiagnosticQuality(true);
	//
	// log.info(displayService.retrieveWeasisLaunchUrl(weasisIHESearchCriteria));
	// log.info(""+weasisIHESearchCriteria.hashCode());

	//
	// }

}
