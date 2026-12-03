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
import org.viewer.hub.back.service.OverrideConfigService;
import org.viewer.hub.back.service.PackageService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * What a Weasis 5 client asks beside the configuration it was given must be answered
 * "not found", never by a page of the application.
 */
class OverrideConfigControllerTest {

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders
			.standaloneSetup(new OverrideConfigController(Mockito.mock(OverrideConfigService.class),
					Mockito.mock(PackageService.class)))
			.build();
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
