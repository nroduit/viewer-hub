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

package org.viewer.hub.back.security;

import org.junit.jupiter.api.Test;
import org.viewer.hub.back.entity.WeasisPropertyEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigurationTrustTest {

	private static final Map<String, String> SIGNED = new HashMap<>();

	static {
		SIGNED.put("weasis.name", "Weasis");
		SIGNED.put("locale.lang.code", "en");
		SIGNED.put("weasis.plugins.10", "${weasis.codebase.url}/bundle/weasis-core.jar");
		SIGNED.put("weasis.launcher.jvm-options", "-XX:MaxRAMPercentage=25");
		SIGNED.put("flatlaf.uiScale", null);
	}

	private static WeasisPropertyEntity property(String code, String value) {
		WeasisPropertyEntity property = new WeasisPropertyEntity();
		property.setCode(code);
		property.setValue(value);
		return property;
	}

	private static List<WeasisPropertyEntity> packageAsSigned() {
		return SIGNED.entrySet().stream().map(e -> property(e.getKey(), e.getValue())).toList();
	}

	@Test
	void should_sign_when_theGroupChangesOnlyPreferences() {
		List<WeasisPropertyEntity> served = packageAsSigned().stream()
			.map(p -> p.getCode().equals("locale.lang.code") ? property("locale.lang.code", "fr") : p)
			.filter(p -> !p.getCode().equals("weasis.name"))
			.toList();

		assertEquals(Optional.empty(), ConfigurationTrust.whyNotSigned(SIGNED, packageAsSigned()));
		assertEquals(Optional.empty(), ConfigurationTrust.whyNotSigned(SIGNED, served));
		// A protected property without value in the package may be left out or left empty
		assertEquals(Optional.empty(), ConfigurationTrust.whyNotSigned(SIGNED, packageAsSigned().stream()
			.map(p -> p.getCode().equals("flatlaf.uiScale") ? property("flatlaf.uiScale", "") : p)
			.toList()));
	}

	@Test
	void should_notSign_when_theGroupTouchesTheCodeOrTheTrustOfTheClient() {
		List<WeasisPropertyEntity> jvmOptions = packageAsSigned().stream()
			.map(p -> p.getCode().equals("weasis.launcher.jvm-options")
					? property(p.getCode(), "-javaagent:/tmp/agent.jar") : p)
			.toList();
		List<WeasisPropertyEntity> added = new java.util.ArrayList<>(packageAsSigned());
		added.add(property("javax.net.ssl.trustStore", "/tmp/store"));
		List<WeasisPropertyEntity> twice = new java.util.ArrayList<>(packageAsSigned());
		twice.add(property("weasis.plugins.10", "https://elsewhere.example/evil.jar"));
		List<WeasisPropertyEntity> removed = packageAsSigned().stream()
			.filter(p -> !p.getCode().equals("weasis.plugins.10"))
			.toList();

		assertTrue(ConfigurationTrust.whyNotSigned(SIGNED, jvmOptions).orElseThrow().contains("jvm-options"));
		assertTrue(ConfigurationTrust.whyNotSigned(SIGNED, added).orElseThrow().contains("not in the signed"));
		assertTrue(ConfigurationTrust.whyNotSigned(SIGNED, twice).orElseThrow().contains("twice"));
		assertTrue(ConfigurationTrust.whyNotSigned(SIGNED, removed).orElseThrow().contains("weasis.plugins.10"));
	}

	@Test
	void should_protectWhatDecidesTheCodeTheJvmAndTheTrust() {
		assertTrue(ConfigurationTrust.isProtected("weasis.plugins.policy"));
		assertTrue(ConfigurationTrust.isProtected("weasis.launcher.jvm-options.linux"));
		assertTrue(ConfigurationTrust.isProtected("weasis.commands.remote.audit"));
		assertTrue(ConfigurationTrust.isProtected("Javax.Net.Ssl.TrustStore"));
		assertTrue(ConfigurationTrust.isProtected("jdk.tls.disabledAlgorithms"));
		assertFalse(ConfigurationTrust.isProtected("weasis.name"));
		assertFalse(ConfigurationTrust.isProtected("locale.lang.code"));
	}

}
