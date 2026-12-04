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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Signs the configuration served to Weasis 5 clients with the site key, in the format the
 * Weasis launcher verifies: {@code <keyId>:<base64 Ed25519 signature>} of the exact bytes.
 */
@Slf4j
@Component
public class ConfigurationSigner {

	private static final String ALGORITHM = "Ed25519";

	private static final String KEY_FILE_EXTENSION = ".key";

	/** The id names a .pub file in the integrity-keys folder of the Weasis installations */
	private static final Pattern KEY_ID = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]{0,63}");

	private final PrivateKey privateKey;

	private final String keyId;

	/** Default validity of a signature of the hub */
	static final Duration DEFAULT_VALIDITY = Duration.ofHours(24);

	private final Duration validity;

	/**
	 * Reads the site key; a key that is configured but cannot be read stops the start, so
	 * that a site never serves unsigned configurations without knowing it.
	 * @param properties site key settings
	 */
	public ConfigurationSigner(WeasisIntegrityProperties properties) {
		this.validity = properties.validity() == null || properties.validity().isZero()
				|| properties.validity().isNegative() ? DEFAULT_VALIDITY : properties.validity();
		String base64Key = readKey(properties);
		if (base64Key == null) {
			this.privateKey = null;
			this.keyId = null;
			LOG.info("No site key: the configuration served to Weasis 5 clients is not signed");
			return;
		}
		this.keyId = resolveKeyId(properties);
		try {
			this.privateKey = KeyFactory.getInstance(ALGORITHM)
				.generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(base64Key.strip())));
		}
		catch (GeneralSecurityException | IllegalArgumentException e) {
			throw new IllegalStateException(
					"The site key %s is not an Ed25519 private key in base64 PKCS#8".formatted(this.keyId), e);
		}
		LOG.info("The configuration served to Weasis 5 clients is signed with the site key {}", this.keyId);
	}

	private static String readKey(WeasisIntegrityProperties properties) {
		if (hasText(properties.key())) {
			return properties.key();
		}
		if (!hasText(properties.keyFile())) {
			return null;
		}
		try {
			return Files.readString(Path.of(properties.keyFile()));
		}
		catch (IOException e) {
			throw new IllegalStateException("Cannot read the site key file %s".formatted(properties.keyFile()), e);
		}
	}

	private static String resolveKeyId(WeasisIntegrityProperties properties) {
		String id = properties.keyId();
		if (!hasText(id) && !hasText(properties.key())) {
			String fileName = Path.of(properties.keyFile()).getFileName().toString();
			id = fileName.endsWith(KEY_FILE_EXTENSION)
					? fileName.substring(0, fileName.length() - KEY_FILE_EXTENSION.length()) : fileName;
		}
		if (!hasText(id) || !KEY_ID.matcher(id).matches()) {
			throw new IllegalStateException(
					"The site key needs an id made of letters, digits, '.', '_' or '-' (weasis.integrity.key-id)");
		}
		return id;
	}

	private static boolean hasText(String value) {
		return value != null && !value.isBlank();
	}

	/**
	 * The expiry of a signature made now: the end of the period after the current one, with
	 * periods of the validity counted from the epoch, so that the base.json and its signature,
	 * asked separately, carry the same expiry except at the turn of a period. A Weasis client
	 * refuses a signature past its expiry, so that a captured configuration is not replayed.
	 * @param now current time
	 * @return the expiry, between one and two validities ahead
	 */
	public Instant expiry(Instant now) {
		long period = this.validity.toSeconds();
		long start = Math.floorDiv(now.getEpochSecond(), period) * period;
		return Instant.ofEpochSecond(start + 2 * period);
	}

	/**
	 * Whether a site key signs the configuration.
	 * @return true when a site key is configured
	 */
	public boolean isEnabled() {
		return this.privateKey != null;
	}

	/**
	 * The detached signature of the bytes, as the content of base.json.sig.
	 * @param bytes exact bytes of the served configuration
	 * @return the signature, empty when no site key is configured
	 */
	public Optional<String> sign(byte[] bytes) {
		if (!this.isEnabled()) {
			return Optional.empty();
		}
		try {
			Signature signer = Signature.getInstance(ALGORITHM);
			signer.initSign(this.privateKey);
			signer.update(bytes);
			return Optional.of(this.keyId + ":" + Base64.getEncoder().encodeToString(signer.sign()) + "\n");
		}
		catch (GeneralSecurityException e) {
			throw new IllegalStateException("Cannot sign with the site key %s".formatted(this.keyId), e);
		}
	}

}
