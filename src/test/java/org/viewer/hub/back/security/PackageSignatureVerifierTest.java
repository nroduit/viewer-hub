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
import java.security.Signature;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The hub adopts the integrity object of a package only when its base.json is signed by a
 * trusted key, checked as the Weasis launcher checks it.
 */
class PackageSignatureVerifierTest {

	private static final byte[] BASE_JSON = "{\"integrity\":{\"algorithm\":\"sha256\",\"files\":{}}}"
		.getBytes(StandardCharsets.UTF_8);

	private static KeyPair keyPair;

	@BeforeAll
	static void generateKeyPair() throws Exception {
		keyPair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
	}

	/** As IntegrityTool sign writes base.json.sig */
	private static byte[] signatureFile(String keyId, byte[] bytes) throws Exception {
		Signature signer = Signature.getInstance("Ed25519");
		signer.initSign(keyPair.getPrivate());
		signer.update(bytes);
		return (keyId + ":" + Base64.getEncoder().encodeToString(signer.sign()) + "\n")
			.getBytes(StandardCharsets.UTF_8);
	}

	private static PackageSignatureVerifier verifierTrusting(Path dir, String keyId) throws Exception {
		Files.writeString(dir.resolve(keyId + ".pub"),
				Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()) + "\n");
		return new PackageSignatureVerifier(new WeasisIntegrityProperties(null, null, null, dir.toString(), null, null));
	}

	@Test
	void should_trustTheWeasisReleaseKeys() {
		assertTrue(PackageSignatureVerifier.releaseKeys()
			.stream()
			.anyMatch(key -> key.id().equals("weasis-release-2026")));
	}

	@Test
	void should_returnTheKey_when_thePackageIsSignedByAPackageKeyOfTheSite(@TempDir Path dir) throws Exception {
		PackageSignatureVerifier verifier = verifierTrusting(dir, "site-build");

		assertEquals(Optional.of("site-build"), verifier.verify(BASE_JSON, signatureFile("site-build", BASE_JSON)));
	}

	@Test
	void should_refuse_when_theBaseJsonOrTheSignatureIsNotTheSigned(@TempDir Path dir) throws Exception {
		PackageSignatureVerifier verifier = verifierTrusting(dir, "site-build");
		byte[] tampered = BASE_JSON.clone();
		tampered[tampered.length - 2] = '1';

		assertEquals(Optional.empty(), verifier.verify(tampered, signatureFile("site-build", BASE_JSON)));
		// Signed by a key the hub does not trust, under another id
		assertEquals(Optional.empty(), verifier.verify(BASE_JSON, signatureFile("other", BASE_JSON)));
		assertEquals(Optional.empty(), verifier.verify(BASE_JSON, "site-build:not base64".getBytes()));
		assertEquals(Optional.empty(), verifier.verify(BASE_JSON, null));
	}

	@Test
	void should_refuse_when_onlyTheReleaseKeysAreTrusted() throws Exception {
		PackageSignatureVerifier verifier = new PackageSignatureVerifier(
				new WeasisIntegrityProperties(null, null, null, null, null, null));

		assertEquals(Optional.empty(), verifier.verify(BASE_JSON, signatureFile("weasis-release-2026", BASE_JSON)));
	}

	@Test
	void should_stopTheStart_when_thePackageKeysCannotBeRead(@TempDir Path dir) throws Exception {
		assertThrows(IllegalStateException.class, () -> new PackageSignatureVerifier(
				new WeasisIntegrityProperties(null, null, null, dir.resolve("missing").toString(), null, null)));
		Files.writeString(dir.resolve("broken.pub"), "not a key");
		assertThrows(IllegalStateException.class,
				() -> new PackageSignatureVerifier(new WeasisIntegrityProperties(null, null, null, dir.toString(), null, null)));
	}

	/**
	 * A package version pointed to an older build, signed and genuine, is not signed again by
	 * the hub when it is older than the floor.
	 */
	@Test
	void should_refuseAPackageOlderThanTheFloor() {
		PackageSignatureVerifier verifier = new PackageSignatureVerifier(
				new WeasisIntegrityProperties(null, null, null, null, null, "5.0.2"));

		assertEquals("5.0.2", verifier.floor());
		assertTrue(verifier.isBelowFloor("5.0.1"));
		assertTrue(verifier.isBelowFloor("5.0.2-beta.1"));
		assertTrue(verifier.isBelowFloor(null));
		assertTrue(!verifier.isBelowFloor("5.0.2"));
		assertTrue(!verifier.isBelowFloor("5.1.0"));
		// Without a floor, any version
		assertTrue(!new PackageSignatureVerifier(new WeasisIntegrityProperties(null, null, null, null, null, null))
			.isBelowFloor("4.0.0"));
	}

}
