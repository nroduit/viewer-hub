package org.weasis.manager.back.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.weasis.manager.back.model.WeasisSearchCriteria;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.DisplayService;
import org.weasis.manager.back.service.ManifestService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
@Slf4j
class DisplayServiceImplTest {

	private final CacheService cacheServiceMock = Mockito.mock(CacheService.class);

	private final ManifestService manifestServiceMock = Mockito.mock(ManifestService.class);

	private DisplayService displayService;

	@BeforeEach
	public void setUp() {
		displayService = new DisplayServiceImpl(cacheServiceMock, manifestServiceMock);
		ReflectionTestUtils.setField(displayService, "weasisManagerServerUrl", "http://test.com");
	}

	@Test
	void when_retrievingWeasisLaunchUrl_should_callMethodToBuildKey() {
		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();

		// Call service
		displayService.retrieveWeasisLaunchUrl(weasisSearchCriteria, null);

		// Test results
		Mockito.verify(cacheServiceMock, Mockito.times(1))
			.constructManifestKeyDependingOnSearchParameters(Mockito.any());
	}

	@Test
	void when_retrievingWeasisLaunchUrl_withKeyAlreadyExistingInCache_should_notCallServiceToBuildManifest() {
		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();

		// Mock
		Mockito.when(cacheServiceMock.constructManifestKeyDependingOnSearchParameters(weasisSearchCriteria))
			.thenReturn(null);

		// Call service
		displayService.retrieveWeasisLaunchUrl(weasisSearchCriteria, null);

		// Test results
		Mockito.verify(manifestServiceMock, Mockito.never())
			.buildManifest(Mockito.anyString(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_retrievingWeasisLaunchUrl_withKeyNotExistingInCache_should_callServiceToBuildManifest() {
		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();

		// Mock
		Mockito.when(cacheServiceMock.constructManifestKeyDependingOnSearchParameters(weasisSearchCriteria))
			.thenReturn("key");

		// Call service
		displayService.retrieveWeasisLaunchUrl(weasisSearchCriteria, null);

		// Test results
		Mockito.verify(manifestServiceMock, Mockito.times(1))
			.buildManifest(Mockito.anyString(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_retrievingWeasisLaunchUrl_with_noArgumentCommand_should_buildValidLaunchUrl() {
		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setPro(List.of("pro"));
		weasisSearchCriteria.setUser("user");
		weasisSearchCriteria.setHost("host");
		weasisSearchCriteria.setExtCfg("extCfg");

		// Mock
		Mockito.when(cacheServiceMock.constructManifestKeyDependingOnSearchParameters(weasisSearchCriteria))
			.thenReturn("key");

		// Call service
		String launchUrl = displayService.retrieveWeasisLaunchUrl(weasisSearchCriteria, null);

		// Test results
		assertEquals(
				"weasis://$dicom:get -w \"http://test.com/manifest?key=key\" $weasis:config wcfg=\"http://test.com/weasisconfig/ws/launchConfig?pro=pro&user=user&host=host&ext-cfg=extCfg\"",
				launchUrl);
	}

	@Test
	void when_retrievingWeasisLaunchUrl_with_argumentCommand_should_buildValidLaunchUrl() {
		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setPro(List.of("pro"));
		weasisSearchCriteria.setUser("user");
		weasisSearchCriteria.setHost("host");
		weasisSearchCriteria.setExtCfg("extCfg");
		weasisSearchCriteria.setArg(List.of("$acquire:patient -s H4s"));

		// Mock
		Mockito.when(cacheServiceMock.constructManifestKeyDependingOnSearchParameters(weasisSearchCriteria))
			.thenReturn("key");

		// Call service
		String launchUrl = displayService.retrieveWeasisLaunchUrl(weasisSearchCriteria, null);

		// Test results
		assertEquals(
				"weasis://$acquire:patient -s H4s $weasis:config wcfg=\"http://test.com/weasisconfig/ws/launchConfig?pro=pro&user=user&host=host&ext-cfg=extCfg\"",
				launchUrl);
	}

}
