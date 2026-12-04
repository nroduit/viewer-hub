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

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.viewer.hub.back.config.properties.WeasisIntegrityProperties;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The signature must be the one the Weasis launcher verifies: {@code <keyId>:<base64>},
 * Ed25519 over the exact bytes, with the key files written by the Weasis IntegrityTool.
 */
class ConfigurationSignerTest {

	private static final byte[] CONFIGURATION = "{\"weasisPreferences\":[]}".getBytes(StandardCharsets.UTF_8);

	private static KeyPair keyPair;

	private static String privateKeyBase64;

	@BeforeAll
	static void generateKeyPair() throws Exception {
		keyPair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
		privateKeyBase64 = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());
	}

	/** Verifies like the Weasis launcher: the id before the colon, then the signature. */
	private static boolean verifies(String signatureFile, String expectedId, PublicKey publicKey,
			byte[] bytes) throws Exception {
		String text = signatureFile.strip();
		int colon = text.indexOf(':');
		if (colon <= 0 || !text.substring(0, colon).equals(expectedId)) {
			return false;
		}
		Signature verifier = Signature.getInstance("Ed25519");
		verifier.initVerify(publicKey);
		verifier.update(bytes);
		return verifier.verify(Base64.getDecoder().decode(text.substring(colon + 1)));
	}

	@Test
	void should_signWithTheIdOfTheKeyFile_when_theKeyFileOfIntegrityToolIsGiven(@TempDir Path dir) throws Exception {
		Path keyFile = dir.resolve("site-example.key");
		Files.writeString(keyFile, privateKeyBase64 + "\n");

		ConfigurationSigner signer = new ConfigurationSigner(
				new WeasisIntegrityProperties(keyFile.toString(), null, null, null));

		assertTrue(signer.isEnabled());
		String signature = signer.sign(CONFIGURATION).orElseThrow();
		assertTrue(signature.startsWith("site-example:"), signature);
		assertTrue(verifies(signature, "site-example", keyPair.getPublic(), CONFIGURATION));
	}

	@Test
	void should_giveTheSameSignature_when_theSameBytesAreSignedAgain() {
		ConfigurationSigner signer = new ConfigurationSigner(
				new WeasisIntegrityProperties(null, privateKeyBase64, "site-example", null));

		assertEquals(signer.sign(CONFIGURATION).orElseThrow(), signer.sign(CONFIGURATION).orElseThrow());
	}

	@Test
	void should_notVerify_when_theBytesChange() throws Exception {
		ConfigurationSigner signer = new ConfigurationSigner(
				new WeasisIntegrityProperties(null, privateKeyBase64, "site-example", null));

		String signature = signer.sign(CONFIGURATION).orElseThrow();

		assertFalse(verifies(signature, "site-example", keyPair.getPublic(),
				"{\"weasisPreferences\":[1]}".getBytes(StandardCharsets.UTF_8)));
	}

	@Test
	void should_signNothing_when_noSiteKeyIsConfigured() {
		ConfigurationSigner signer = new ConfigurationSigner(new WeasisIntegrityProperties(null, " ", null, null));

		assertFalse(signer.isEnabled());
		assertTrue(signer.sign(CONFIGURATION).isEmpty());
	}

	@Test
	void should_refuseToStart_when_theSiteKeyCannotBeUsed(@TempDir Path dir) {
		// A key given as a value has no file name to take its id from
		assertThrows(IllegalStateException.class,
				() -> new ConfigurationSigner(new WeasisIntegrityProperties(null, privateKeyBase64, null, null)));
		// The id names a file of the installations
		assertThrows(IllegalStateException.class,
				() -> new ConfigurationSigner(new WeasisIntegrityProperties(null, privateKeyBase64, "../site", null)));
		assertThrows(IllegalStateException.class,
				() -> new ConfigurationSigner(new WeasisIntegrityProperties(null, "not a key", "site-example", null)));
		assertThrows(IllegalStateException.class, () -> new ConfigurationSigner(
				new WeasisIntegrityProperties(dir.resolve("missing.key").toString(), null, null, null)));
	}

}
