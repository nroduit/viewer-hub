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

package org.viewer.hub.back.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * The site key that signs the configuration served to Weasis 5 clients (base.json.sig).
 * Without a key the configuration is served unsigned, which only a preview installation
 * of Weasis accepts.
 *
 * @param keyFile path of the private key written by the Weasis IntegrityTool (keygen):
 * {@code <id>.key}, PKCS#8 in base64; the id of the key is its file name
 * @param key the same private key given as a value, for a key that comes from the
 * environment or the configuration server; needs keyId
 * @param keyId id of the key, the name of its {@code <id>.pub} file in the
 * integrity-keys folder of the Weasis installations; overrides the id of keyFile
 * @param packageKeysDir folder of {@code <id>.pub} keys trusted, beside the Weasis release
 * keys, to sign the base.json of a package uploaded to the hub: for a site that builds its
 * own packages; a package not signed by one of these keys is served unsigned
 * @param validity how long a signature of the hub is valid (default 24 hours): a Weasis
 * client refuses a configuration whose signature expired, so a captured one cannot be
 * replayed for long; between one and two times this duration, so that the base.json and
 * its signature, asked separately, carry the same expiry
 * @param floor oldest package version the hub signs, beside the floor of the Weasis
 * release keys: a package version pointed to an older build is served unsigned
 */
@ConfigurationProperties(prefix = "weasis.integrity")
public record WeasisIntegrityProperties(String keyFile, String key, String keyId, String packageKeysDir,
		java.time.Duration validity, String floor) {

}
