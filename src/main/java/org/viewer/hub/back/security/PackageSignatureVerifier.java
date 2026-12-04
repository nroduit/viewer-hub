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

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.viewer.hub.back.config.properties.WeasisIntegrityProperties;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Verifies the signature of the base.json of a package, as the Weasis build writes it
 * (base.json.sig, {@code <keyId>:<base64 Ed25519>}), before the hub adopts the integrity
 * object of that package and signs it again with the site key. Without this check, whoever
 * could write in the bucket would have the plugin digests of their
 * choice signed by the hub.
 * <p>
 * Trusted keys: the Weasis release keys (weasis/integrity/release-keys.json, the same file
 * as release-keys.json of weasis-launcher), and the {@code <id>.pub} files of
 * weasis.integrity.package-keys-dir for a site that builds its own packages.
 */
@Slf4j
@Component
public class PackageSignatureVerifier {

	private static final String ALGORITHM = "Ed25519";

	static final String RELEASE_KEYS = "/weasis/integrity/release-keys.json";

	private static final String PUBLIC_KEY_EXTENSION = ".pub";

	/** A public key trusted to sign a package, by id */
	record Key(String id, PublicKey publicKey) {
	}

	private final List<Key> keys;

	private final String floor;

	public PackageSignatureVerifier(WeasisIntegrityProperties properties) {
		String releaseFloor = releaseFloor();
		String siteFloor = properties.floor() == null ? "" : properties.floor().strip();
		this.floor = releaseFloor.isEmpty() || (!siteFloor.isEmpty() && compare(siteFloor, releaseFloor) > 0)
				? siteFloor : releaseFloor;
		if (!this.floor.isEmpty()) {
			LOG.info("Packages older than {} are served unsigned", this.floor);
		}
		List<Key> trusted = new ArrayList<>(releaseKeys());
		if (properties.packageKeysDir() != null && !properties.packageKeysDir().isBlank()) {
			trusted.addAll(packageKeys(Path.of(properties.packageKeysDir())));
		}
		this.keys = List.copyOf(trusted);
		LOG.info("Packages are trusted when their base.json is signed by one of {}",
				this.keys.stream().map(Key::id).toList());
	}

	/**
	 * The id of the trusted key that signed the base.json of a package.
	 * @param baseJson exact bytes of the base.json of the package
	 * @param signatureFile content of its base.json.sig
	 * @return the id of the key, empty when the signature does not verify with a trusted key
	 */
	public Optional<String> verify(byte[] baseJson, byte[] signatureFile) {
		if (baseJson == null || signatureFile == null) {
			return Optional.empty();
		}
		String text = new String(signatureFile, StandardCharsets.UTF_8).strip();
		String id = null;
		int colon = text.indexOf(':');
		if (colon > 0) {
			id = text.substring(0, colon);
			text = text.substring(colon + 1).strip();
		}
		byte[] signature;
		try {
			signature = Base64.getDecoder().decode(text);
		}
		catch (IllegalArgumentException e) {
			return Optional.empty();
		}
		for (Key key : this.keys) {
			if (id != null && !id.equals(key.id())) {
				continue;
			}
			try {
				Signature verifier = Signature.getInstance(ALGORITHM);
				verifier.initVerify(key.publicKey());
				verifier.update(baseJson);
				if (verifier.verify(signature)) {
					return Optional.of(key.id());
				}
			}
			catch (GeneralSecurityException e) {
				LOG.debug("The key {} cannot verify a package signature", key.id(), e);
			}
		}
		return Optional.empty();
	}

	/**
	 * The oldest package version the hub signs: the floor of the Weasis release keys (the
	 * oldest version without a known security issue) or weasis.integrity.floor, the higher.
	 * @return the floor, empty for none
	 */
	public String floor() {
		return this.floor;
	}

	/**
	 * Whether a package version is older than the floor, so that a package version pointed to
	 * an older build, signed and genuine, is not signed again by the hub.
	 * @param version weasis.version of the signed base.json of the package
	 * @return true when it may not be signed
	 */
	public boolean isBelowFloor(String version) {
		if (this.floor.isEmpty()) {
			return false;
		}
		return version == null || version.isBlank() || compare(version, this.floor) < 0;
	}

	static String releaseFloor() {
		try (InputStream in = PackageSignatureVerifier.class.getResourceAsStream(RELEASE_KEYS)) {
			if (in == null) {
				return "";
			}
			return JsonMapper.builder().build().readTree(in).path("floor").asString("").strip();
		}
		catch (IOException e) {
			throw new IllegalStateException("Cannot read the Weasis release keys", e);
		}
	}

	/**
	 * Orders versions as the Weasis launcher does: 5.0.1 > 5.0.0 > 5.0.0-rc.1 >
	 * 5.0.0-beta.2, numbers first, a release after its previews.
	 */
	public static int compare(String a, String b) {
		String[] va = split(a);
		String[] vb = split(b);
		int c = compareIdentifiers(va[0].split("\\."), vb[0].split("\\."), true);
		if (c != 0) {
			return c;
		}
		if (va[1].isEmpty() || vb[1].isEmpty()) {
			return Boolean.compare(va[1].isEmpty(), vb[1].isEmpty());
		}
		return compareIdentifiers(va[1].split("[.-]"), vb[1].split("[.-]"), false);
	}

	private static String[] split(String version) {
		String v = version.strip();
		int dash = v.indexOf('-');
		return dash < 0 ? new String[] { v, "" } : new String[] { v.substring(0, dash), v.substring(dash + 1) };
	}

	private static int compareIdentifiers(String[] a, String[] b, boolean padWithZero) {
		int n = Math.max(a.length, b.length);
		for (int i = 0; i < n; i++) {
			if (!padWithZero && (i >= a.length || i >= b.length)) {
				return Integer.compare(a.length, b.length);
			}
			String x = i < a.length ? a[i] : "0";
			String y = i < b.length ? b[i] : "0";
			boolean nx = x.matches("\\d+");
			boolean ny = y.matches("\\d+");
			int c;
			if (nx && ny) {
				c = new java.math.BigInteger(x).compareTo(new java.math.BigInteger(y));
			}
			else if (nx != ny) {
				c = nx ? -1 : 1;
			}
			else {
				c = x.toLowerCase(java.util.Locale.ROOT).compareTo(y.toLowerCase(java.util.Locale.ROOT));
			}
			if (c != 0) {
				return c;
			}
		}
		return 0;
	}

	static List<Key> releaseKeys() {
		List<Key> keys = new ArrayList<>();
		try (InputStream in = PackageSignatureVerifier.class.getResourceAsStream(RELEASE_KEYS)) {
			if (in == null) {
				throw new IllegalStateException("The Weasis release keys %s are missing".formatted(RELEASE_KEYS));
			}
			JsonNode root = JsonMapper.builder().build().readTree(in);
			for (JsonNode node : root.path("keys")) {
				key(node.path("id").asString(), node.path("publicKey").asString()).ifPresent(keys::add);
			}
		}
		catch (IOException e) {
			throw new IllegalStateException("Cannot read the Weasis release keys", e);
		}
		return keys;
	}

	/**
	 * The {@code <id>.pub} keys of a folder; a folder that is configured but cannot be
	 * read stops the start, so that a site never serves its packages unsigned without
	 * knowing it.
	 */
	static List<Key> packageKeys(Path dir) {
		if (!Files.isDirectory(dir)) {
			throw new IllegalStateException(
					"The package keys folder %s does not exist (weasis.integrity.package-keys-dir)".formatted(dir));
		}
		List<Key> keys = new ArrayList<>();
		try (Stream<Path> files = Files.list(dir)) {
			for (Path file : files.filter(f -> f.getFileName().toString().endsWith(PUBLIC_KEY_EXTENSION))
				.sorted()
				.toList()) {
				String name = file.getFileName().toString();
				String id = name.substring(0, name.length() - PUBLIC_KEY_EXTENSION.length());
				keys.add(key(id, Files.readString(file)).orElseThrow(() -> new IllegalStateException(
						"The package key %s is not an Ed25519 public key in base64 X.509".formatted(file))));
			}
		}
		catch (IOException e) {
			throw new IllegalStateException("Cannot read the package keys of %s".formatted(dir), e);
		}
		return keys;
	}

	static Optional<Key> key(String id, String base64) {
		if (id == null || id.isBlank() || base64 == null) {
			return Optional.empty();
		}
		try {
			PublicKey publicKey = KeyFactory.getInstance(ALGORITHM)
				.generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(base64.strip())));
			return Optional.of(new Key(id, publicKey));
		}
		catch (GeneralSecurityException | IllegalArgumentException e) {
			LOG.warn("The key {} is not an Ed25519 public key", id);
			return Optional.empty();
		}
	}

}
