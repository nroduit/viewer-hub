package org.weasis.manager.back.controller;

import static org.hamcrest.Matchers.containsString;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.context.WebApplicationContext;
import org.weasis.manager.back.enums.PreferredType;
import org.weasis.manager.back.model.PerformanceModel;
import org.weasis.manager.back.service.impl.LaunchPreferenceServiceImpl;

/**
 * Tests for LaunchConfigController
 */
@WithMockUser
@ExtendWith(SpringExtension.class)
// @WebFluxTest(controllers = LaunchConfigController.class)
@WebMvcTest(controllers = LaunchConfigController.class)
class LaunchConfigControllerTest {

	private MockMvc mockMvc;

	// @Autowired
	// private WebTestClient webTestClient;

	@MockBean
	private LaunchPreferenceServiceImpl launchPreferenceService;

	@BeforeEach
	public void setUp(WebApplicationContext wac) {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
	}

	/**
	 * Test Get Launch Config
	 * <p>
	 * Expected: - mocked launch values have been found for the host in parameter - status
	 * is OK - weasisconfig generated contains property "alternatecdb"
	 * @throws Exception thrown
	 */
	// @Test
	// TODO: load properties differently with config-server + configure Freemarker !!!
	void shouldRetrieveLaunchesByHostUserConfigOrderByTargetsAndFiltered() throws Exception {
		// Mocked data
		MultiValueMap<String, String> propertiesMap = new LinkedMultiValueMap<>();
		propertiesMap.add(PreferredType.EXT_CFG.getCode(), "alternatecdb");
		propertiesMap.add("svr", "http://weasis-dev.hcuge.ch");
		propertiesMap.add("pro", "weasis.i18n ${svr}/weasis-i18n\n");
		propertiesMap.add("cfgExt", "${cdbExt}/conf/ext-config${extCfg!}.properties");
		propertiesMap.add("cfg", "${cdb}/conf/config.properties");
		propertiesMap.add("cdb", "${svr}/weasis${ver!}");
		propertiesMap.add("cdbExt", "${svr}/weasis-ext${ver!}");
		propertiesMap.add("host", "pc-13850");

		// Mock service to return launch value
		Mockito.when(launchPreferenceService.buildLaunchConfiguration(Mockito.any(), Mockito.eq(null),
				Mockito.anyString(), Mockito.anyString())).thenReturn(propertiesMap);
		Mockito.doCallRealMethod().when(launchPreferenceService).freeMarkerModelMapping(Mockito.any(Model.class),
				Mockito.any(MultiValueMap.class));

		// Call service and test results
		// webTestClient.mutateWith(csrf()).get()
		// .uri(uriBuilder -> uriBuilder.path("/ws/launchConfig").queryParam("host",
		// "pc-13850").build())
		// .exchange().expectStatus().isOk()
		// .expectBody(String.class)
		// .isEqualTo( "<property name=\"felix.extended.config.properties\"
		// value=\"http://weasis-dev.hcuge.ch/weasis-ext/conf/ext-config-alternatecdb.properties\"
		// />");
		this.mockMvc.perform(MockMvcRequestBuilders.get("/ws/launchConfig").param("host", "pc-13850"))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.content().string(containsString(
						"<property name=\"felix.extended.config.properties\" value=\"http://weasis-dev.hcuge.ch/weasis-ext/conf/ext-config-alternatecdb.properties\" />")));
	}

	@Test
	void when_perfModel_with_validData_should_beOk() throws Exception {
		// PerformanceModel to send
		PerformanceModel performanceModel = new PerformanceModel("userId", "host", "type", "seriesUID", "modality", 1,
				2l, 3l, "rate", 4);
		// Post and test results
		perfModelShouldBeOk(performanceModel);
	}

	@Test
	void when_perfModel_with_userIdMissing_should_beBadRequest() throws Exception {
		// PerformanceModel to send
		PerformanceModel performanceModel = new PerformanceModel("", "host", "type", "seriesUID", "modality", 1, 2l, 3l,
				"rate", 4);
		// Post and test results
		perfModelShouldBeBadRequest(performanceModel);
	}

	@Test
	void when_perfModel_with_hostMissing_should_beBadRequest() throws Exception {
		// PerformanceModel to send
		PerformanceModel performanceModel = new PerformanceModel("userId", "", "type", "seriesUID", "modality", 1, 2l,
				3l, "rate", 4);
		// Post and test results
		perfModelShouldBeBadRequest(performanceModel);
	}

	@Test
	void when_perfModel_with_typeMissing_should_beBadRequest() throws Exception {
		// PerformanceModel to send
		PerformanceModel performanceModel = new PerformanceModel("userId", "host", "", "seriesUID", "modality", 1, 2l,
				3l, "rate", 4);
		// Post and test results
		perfModelShouldBeBadRequest(performanceModel);
	}

	@Test
	void when_perfModel_with_seriesUIDMissing_should_beBadRequest() throws Exception {
		// PerformanceModel to send
		PerformanceModel performanceModel = new PerformanceModel("userId", "host", "type", "", "modality", 1, 2l, 3l,
				"rate", 4);
		// Post and test results
		perfModelShouldBeBadRequest(performanceModel);
	}

	@Test
	void when_perfModel_with_modalityMissing_should_beBadRequest() throws Exception {
		// PerformanceModel to send
		PerformanceModel performanceModel = new PerformanceModel("userId", "host", "type", "seriesUID", "", 1, 2l, 3l,
				"rate", 4);
		// Post and test results
		perfModelShouldBeBadRequest(performanceModel);
	}

	@Test
	void when_perfModel_with_nbImagesMissing_should_beBadRequest() throws Exception {
		// PerformanceModel to send
		PerformanceModel performanceModel = new PerformanceModel("userId", "host", "type", "seriesUID", "modality",
				null, 2l, 3l, "rate", 4);
		// Post and test results
		perfModelShouldBeBadRequest(performanceModel);
	}

	@Test
	void when_perfModel_with_sizeMissing_should_beBadRequest() throws Exception {
		// PerformanceModel to send
		PerformanceModel performanceModel = new PerformanceModel("userId", "host", "type", "seriesUID", "modality", 1,
				null, 3l, "rate", 4);
		// Post and test results
		perfModelShouldBeBadRequest(performanceModel);
	}

	@Test
	void when_perfModel_with_timeMissing_should_beBadRequest() throws Exception {
		// PerformanceModel to send
		PerformanceModel performanceModel = new PerformanceModel("userId", "host", "type", "seriesUID", "modality", 1,
				2l, null, "rate", 4);
		// Post and test results
		perfModelShouldBeBadRequest(performanceModel);
	}

	@Test
	void when_perfModel_with_rateMissing_should_beBadRequest() throws Exception {
		// PerformanceModel to send
		PerformanceModel performanceModel = new PerformanceModel("userId", "host", "type", "seriesUID", "modality", 1,
				2l, 3l, "", 4);
		// Post and test results
		perfModelShouldBeBadRequest(performanceModel);
	}

	@Test
	void when_perfModel_with_errorsMissing_should_beBadRequest() throws Exception {
		// PerformanceModel to send
		PerformanceModel performanceModel = new PerformanceModel("userId", "host", "type", "seriesUID", "modality", 1,
				2l, 3l, "", null);
		// Post and test results
		perfModelShouldBeBadRequest(performanceModel);
	}

	/**
	 * Depending on input should be bad request
	 * @param performanceModel PerformanceModel to send
	 * @throws Exception thrown
	 */
	private void perfModelShouldBeBadRequest(PerformanceModel performanceModel) throws Exception {
		ObjectMapper objectMapper = new ObjectMapper();
		String perfModelString = objectMapper.writeValueAsString(performanceModel);

		// Call service and test results
		// webTestClient.mutateWith(csrf()).post().uri(uriBuilder ->
		// uriBuilder.path("/ws/launchConfig/perf").build())
		// .bodyValue(perfModelString).header(HttpHeaders.CONTENT_TYPE,
		// MediaType.APPLICATION_JSON_VALUE)
		// .exchange().expectStatus().isBadRequest();
		this.mockMvc
				.perform(MockMvcRequestBuilders.post("/ws/launchConfig/perf")
						.contentType(MediaType.APPLICATION_JSON_VALUE).content(perfModelString))
				.andExpect(MockMvcResultMatchers.status().isBadRequest());
	}

	/**
	 * Depending on input should be ok
	 * @param performanceModel PerformanceModel to send
	 * @throws Exception thrown
	 */
	private void perfModelShouldBeOk(PerformanceModel performanceModel) throws Exception {
		ObjectMapper objectMapper = new ObjectMapper();
		String perfModelString = objectMapper.writeValueAsString(performanceModel);

		// Call service and test results
		// webTestClient.mutateWith(csrf()).post().uri(uriBuilder ->
		// uriBuilder.path("/ws/launchConfig/perf").build())
		// .bodyValue(perfModelString).header(HttpHeaders.CONTENT_TYPE,
		// MediaType.APPLICATION_JSON_VALUE)
		// .exchange().expectStatus().isOk();
		this.mockMvc
				.perform(MockMvcRequestBuilders.post("/ws/launchConfig/perf")
						.contentType(MediaType.APPLICATION_JSON_VALUE).content(perfModelString))
				.andExpect(MockMvcResultMatchers.status().isOk());
	}

}
