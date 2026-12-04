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
import org.viewer.hub.back.config.properties.WeasisIntegrityProperties;
import org.viewer.hub.back.security.ConfigurationSigner;
import org.viewer.hub.back.service.OverrideConfigService;
import org.viewer.hub.back.service.PackageService;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.Base64;
import java.util.List;
import org.viewer.hub.back.service.PackageService.SignedPackage;
import java.util.Optional;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Collections;
import java.util.ArrayList;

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
		this.mockMvc = this.controllerSignedBy(new ConfigurationSigner(new WeasisIntegrityProperties(null, null, null, null, null, null)));
	}

	private MockMvc controllerSignedBy(ConfigurationSigner signer) {
		return MockMvcBuilders
			.standaloneSetup(new OverrideConfigController(this.overrideConfigService, this.packageService, signer))
			.build();
	}

	private void givenAWeasis5Package(String integrity) {
		this.givenAWeasis5Package(integrity, "weasis-release-2026", new WeasisPropertyEntity[0]);
	}

	private static WeasisPropertyEntity property(long id, String code, String value) {
		WeasisPropertyEntity property = new WeasisPropertyEntity();
		property.setId(id);
		property.setCode(code);
		property.setValue(value);
		return property;
	}

	/** The package in S3 holds these properties as signed; the group serves its own */
	private void givenAWeasis5Package(String integrity, String signedBy, WeasisPropertyEntity... groupProperties) {
		PackageVersionEntity packageVersion = new PackageVersionEntity();
		packageVersion.setId(95L);
		// What the database holds is not what is served nor signed
		packageVersion.setIntegrity("{\"tampered\":true}");
		packageVersion.setIntegrityKey("weasis-release-2026");
		Mockito.when(this.packageService.retrievePackageVersion(95L)).thenReturn(packageVersion);
		Mockito.when(this.packageService.shouldUseJsonParsing(packageVersion)).thenReturn(true);
		Map<String, String> signed = new LinkedHashMap<>();
		signed.put("weasis.name", "Weasis");
		signed.put("weasis.theme", "light");
		signed.put("weasis.plugins.10", "${weasis.codebase.url}/bundle/weasis-core.jar");
		Mockito.when(this.packageService.retrieveSignedPackage(packageVersion))
			.thenReturn(Optional.of(new SignedPackage(signedBy, integrity, signed)));
		List<WeasisPropertyEntity> group = groupProperties.length > 0 ? List.of(groupProperties)
				: List.of(property(12L, "weasis.theme", "dark"), property(11L, "weasis.name", "Weasis"),
						property(13L, "weasis.plugins.10", "${weasis.codebase.url}/bundle/weasis-core.jar"));
		List<WeasisPropertyEntity> reversed = new ArrayList<>(group);
		Collections.reverse(reversed);
		// The database gives the properties in any order
		Mockito.when(this.overrideConfigService.retrieveProperties(95L, 2L, 1L))
			.thenReturn(OverrideConfigEntity.builder().weasisPropertyEntities(group).build(),
					OverrideConfigEntity.builder().weasisPropertyEntities(reversed).build());
	}

	private MockMvc signedController() throws Exception {
		KeyPair keyPair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
		return this.controllerSignedBy(new ConfigurationSigner(new WeasisIntegrityProperties(null,
				Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded()), "site-example", null, null, null)));
	}

	/**
	 * A group may change the preferences of the signed package, not what decides the code,
	 * the JVM or the trust of the client: such a configuration is served unsigned.
	 */
	@Test
	void should_notSignTheConfiguration_when_theGroupAddsOrChangesAProtectedProperty() throws Exception {
		MockMvc signed = this.signedController();

		// A plugin of the group's choice
		this.givenAWeasis5Package(INTEGRITY, "weasis-release-2026", property(11L, "weasis.name", "Weasis"),
				property(13L, "weasis.plugins.10", "https://elsewhere.example/evil.jar"));
		signed.perform(get("/overrideConfig/95/2/1/base.json.sig")).andExpect(status().isNotFound());

		// A property the package does not have becomes a system property of the client
		this.givenAWeasis5Package(INTEGRITY, "weasis-release-2026", property(11L, "weasis.name", "Weasis"),
				property(13L, "weasis.plugins.10", "${weasis.codebase.url}/bundle/weasis-core.jar"),
				property(14L, "javax.net.ssl.trustStore", "/tmp/store"));
		signed.perform(get("/overrideConfig/95/2/1/base.json.sig")).andExpect(status().isNotFound());

		// A protected property removed
		this.givenAWeasis5Package(INTEGRITY, "weasis-release-2026", property(11L, "weasis.name", "Weasis"));
		signed.perform(get("/overrideConfig/95/2/1/base.json.sig")).andExpect(status().isNotFound());

		// A preference changed (the theme) and one left out: still signed
		this.givenAWeasis5Package(INTEGRITY, "weasis-release-2026", property(12L, "weasis.theme", "dark"),
				property(13L, "weasis.plugins.10", "${weasis.codebase.url}/bundle/weasis-core.jar"));
		signed.perform(get("/overrideConfig/95/2/1/base.json.sig")).andExpect(status().isOk());
	}

	@Test
	void should_serveASignatureOfTheServedBytes_when_aSiteKeyIsConfigured() throws Exception {
		KeyPair keyPair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
		MockMvc signed = this.controllerSignedBy(new ConfigurationSigner(new WeasisIntegrityProperties(null,
				Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded()), "site-example", null, null, null)));
		this.givenAWeasis5Package(INTEGRITY);

		byte[] baseJson = signed.perform(get("/overrideConfig/95/2/1/base.json"))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsByteArray();
		String signature = signed.perform(get("/overrideConfig/95/2/1/base.json.sig"))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();

		// What the hub signs expires, so that a captured configuration is not replayed
		String served = new String(baseJson, java.nio.charset.StandardCharsets.UTF_8);
		assertTrue(served.contains("\"expires\":\""), served);
		// As the Weasis launcher verifies it
		assertTrue(signature.startsWith("site-example:"), signature);
		Signature verifier = Signature.getInstance("Ed25519");
		verifier.initVerify(keyPair.getPublic());
		verifier.update(baseJson);
		assertTrue(verifier.verify(Base64.getDecoder().decode(signature.strip().substring("site-example:".length()))));
	}

	/**
	 * The hub does not vouch for digests it has no reason to trust: a package whose
	 * base.json was not signed by a trusted key is served, but not signed.
	 */
	@Test
	void should_notSignTheConfiguration_when_thePackageIsNotSignedByATrustedKey() throws Exception {
		KeyPair keyPair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
		MockMvc signed = this.controllerSignedBy(new ConfigurationSigner(new WeasisIntegrityProperties(null,
				Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded()), "site-example", null, null, null)));
		this.givenAWeasis5Package(INTEGRITY, "", new WeasisPropertyEntity[0]);

		String body = signed.perform(get("/overrideConfig/95/2/1/base.json"))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();
		signed.perform(get("/overrideConfig/95/2/1/base.json.sig")).andExpect(status().isNotFound());

		// Nothing signed, nothing to expire
		assertTrue(!body.contains("expires"), body);
		// Still served with its digests, which a preview installation checks
		assertTrue(body.startsWith("{\"integrity\":" + INTEGRITY + ","), body);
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
		// Always in the order of the ids, whatever the order of the database
		assertTrue(body.indexOf("weasis.name") < body.indexOf("weasis.theme"), body);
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
	void should_answerNotFound_when_theSignatureIsAskedWithoutSiteKey() throws Exception {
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
