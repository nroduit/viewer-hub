/*
 *  Copyright (c) 2022-2026 Weasis Team and other contributors.
 *
 *  This program and the accompanying materials are made available under the terms of the Eclipse
 *  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 *  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.viewer.hub.back.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.viewer.hub.back.entity.OverrideConfigEntity;
import org.viewer.hub.back.entity.PackageVersionEntity;
import org.viewer.hub.back.entity.WeasisPropertyEntity;
import org.viewer.hub.back.service.OverrideConfigService;
import org.viewer.hub.back.service.PackageService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * What a Weasis 5 client asks beside the configuration it was given must be answered
 * "not found", never by a page of the application.
 */
class OverrideConfigControllerTest {

	private static final String INTEGRITY = "{\"algorithm\":\"SHA-256\",\"files\":{\"weasis-core.jar\":{\"sha256\":\"ab12\",\"size\":10}}}";

	private MockMvc mockMvc;

	private OverrideConfigService overrideConfigService;

	private PackageService packageService;

	@BeforeEach
	void setUp() {
		this.overrideConfigService = Mockito.mock(OverrideConfigService.class);
		this.packageService = Mockito.mock(PackageService.class);
		this.mockMvc = MockMvcBuilders
			.standaloneSetup(new OverrideConfigController(this.overrideConfigService, this.packageService))
			.build();
	}

	private void givenAWeasis5Package(String integrity) {
		PackageVersionEntity packageVersion = new PackageVersionEntity();
		packageVersion.setId(95L);
		packageVersion.setIntegrity(integrity);
		Mockito.when(this.packageService.retrievePackageVersion(95L)).thenReturn(packageVersion);
		Mockito.when(this.packageService.shouldUseJsonParsing(packageVersion)).thenReturn(true);
		WeasisPropertyEntity property = new WeasisPropertyEntity();
		property.setCode("weasis.name");
		property.setValue("Weasis");
		Mockito.when(this.overrideConfigService.retrieveProperties(95L, 2L, 1L))
			.thenReturn(OverrideConfigEntity.builder().weasisPropertyEntities(List.of(property)).build());
	}

	@Test
	void should_serveTheConfigurationWithTheIntegrityOfThePackage_when_theBaseJsonPathIsAsked() throws Exception {
		this.givenAWeasis5Package(INTEGRITY);

		String body = this.mockMvc.perform(get("/overrideConfig/95/2/1/base.json"))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();

		assertTrue(body.startsWith("{\"integrity\":" + INTEGRITY + ","), body);
		assertTrue(body.contains("\"weasisPreferences\":[{"), body);
		assertTrue(body.contains("\"code\":\"weasis.name\""), body);
	}

	@Test
	void should_serveTheConfigurationWithoutIntegrity_when_thePackageHasNone() throws Exception {
		this.givenAWeasis5Package("");

		String body = this.mockMvc.perform(get("/overrideConfig/95/2/1/base.json"))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();

		assertFalse(body.contains("integrity"), body);
		assertTrue(body.contains("\"code\":\"weasis.name\""), body);
	}

	@Test
	void should_answerNotFound_when_theSignatureOfTheBaseJsonIsAsked() throws Exception {
		this.givenAWeasis5Package(INTEGRITY);

		this.mockMvc.perform(get("/overrideConfig/95/2/1/base.json.sig")).andExpect(status().isNotFound());
		this.mockMvc.perform(get("/overrideConfig/95/2/1/commands-policy.json")).andExpect(status().isNotFound());
	}

	@Test
	void should_answerNotFound_when_theBaseJsonOfAnUnknownConfigurationIsAsked() throws Exception {
		this.givenAWeasis5Package(INTEGRITY);

		this.mockMvc.perform(get("/overrideConfig/95/2/7/base.json")).andExpect(status().isNotFound());
		this.mockMvc.perform(get("/overrideConfig/95/2/x/base.json")).andExpect(status().isNotFound());
	}

	@Test
	void should_answerNotFound_when_theSignatureOfAConfigurationIsAsked() throws Exception {
		// The client adds ".sig" to the address of its configuration
		this.mockMvc
			.perform(get("/overrideConfig/properties").param("packageVersionId", "95")
				.param("launchConfigId", "2")
				.param("groupId", "1.sig"))
			.andExpect(status().isNotFound());
	}

	@Test
	void should_answerNotFound_when_aFileBesideTheConfigurationIsAsked() throws Exception {
		this.mockMvc.perform(get("/overrideConfig/commands-policy.json")).andExpect(status().isNotFound());
		this.mockMvc.perform(get("/overrideConfig/base.json.sig")).andExpect(status().isNotFound());
	}

	@Test
	void should_answerNotFound_when_thePackageIsUnknown() throws Exception {
		this.mockMvc.perform(get("/overrideConfig/properties").param("packageVersionId", "999"))
			.andExpect(status().isNotFound());
	}

}
