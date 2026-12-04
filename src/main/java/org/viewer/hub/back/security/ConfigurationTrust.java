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

import org.viewer.hub.back.entity.WeasisPropertyEntity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Whether the hub may sign the configuration of a group with its site key: the signature
 * vouches for what the configuration makes a Weasis client load and run, so the group may
 * change the preferences of the signed package, but nothing that decides the code, the JVM
 * or the trust of the client.
 * <p>
 * Every property of a configuration becomes a system property of the Weasis client, so the
 * rule is: no property the signed package does not have, no change to a security-relevant
 * property, and no property given twice. A group outside these rules is served unsigned: a
 * release installation of Weasis then refuses it and runs its installed package.
 */
public final class ConfigurationTrust {

	/**
	 * Properties that decide which code is loaded and how (plugins, launcher, JVM options,
	 * native libraries, download addresses), the command policy, the integrity, and the
	 * properties of the JVM and its network stack.
	 */
	static final List<String> PROTECTED_PREFIXES = List.of("weasis.plugins.", "weasis.plugin.", "weasis.commands.",
			"weasis.integrity", "weasis.config.", "weasis.bootstrap.", "weasis.launcher.", "weasis.codebase",
			"weasis.i18n", "weasis.resources.", "weasis.requires.", "flatlaf.", "jogamp.", "jnlp.", "jogl.",
			"nativewindow.", "newt.", "java.", "javax.", "jdk.", "sun.", "com.sun.", "http.", "https.", "ftp.",
			"socksproxy", "jna.", "felix.", "org.osgi.");

	private ConfigurationTrust() {
	}

	/**
	 * Why the served properties cannot be signed.
	 * @param signedPackage properties of the signed base.json of the package, by code
	 * @param served properties served to the group
	 * @return the reason, empty when the hub may sign them
	 */
	public static Optional<String> whyNotSigned(Map<String, String> signedPackage, List<WeasisPropertyEntity> served) {
		Set<String> seen = new HashSet<>();
		Map<String, String> servedProtected = new HashMap<>();
		for (WeasisPropertyEntity property : served) {
			String code = property.getCode();
			if (code == null) {
				return Optional.of("a property without code");
			}
			if (!seen.add(code)) {
				return Optional.of("%s is given twice".formatted(code));
			}
			if (!signedPackage.containsKey(code)) {
				return Optional.of("%s is not in the signed package".formatted(code));
			}
			if (isProtected(code)) {
				servedProtected.put(code, property.getValue());
			}
		}
		for (Map.Entry<String, String> entry : signedPackage.entrySet()) {
			if (isProtected(entry.getKey())
					&& !Objects.equals(blankToNull(servedProtected.get(entry.getKey())), blankToNull(entry.getValue()))) {
				return Optional.of("%s differs from the signed package".formatted(entry.getKey()));
			}
		}
		return Optional.empty();
	}

	static boolean isProtected(String code) {
		String key = code.strip().toLowerCase(Locale.ROOT);
		return PROTECTED_PREFIXES.stream().anyMatch(key::startsWith);
	}

	private static String blankToNull(String value) {
		return value == null || value.isEmpty() ? null : value;
	}

}
