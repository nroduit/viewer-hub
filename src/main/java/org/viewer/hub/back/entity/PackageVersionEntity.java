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

package org.viewer.hub.back.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * Entity for the table package version.
 */
@Getter
@Setter
@Entity
@Table(name = "package_version")
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class PackageVersionEntity extends AuditEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = 8209781345903940843L;

	@Id
	@Column(name = "id", nullable = false)
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Schema(description = "Id of the package version")
	private Long id;

	private String versionNumber;

	private String qualifier;

	private String i18nVersion;

	private String description;

	private String buildId;

	@Schema(description = "JDK major the package requires (weasis.requires.jdk), from Weasis 5")
	private String requiresJdk;

	@Schema(description = "Runtime modules the package requires (weasis.requires.modules), from Weasis 5")
	private String requiresModules;

	@Schema(description = "Bootstrap protocols the package runs with (weasis.requires.bootstrap), from Weasis 5")
	private String requiresBootstrap;

	/**
	 * The integrity object of the package configuration (SHA-256 and size of each jar),
	 * as raw JSON, served with the configuration so a Weasis 5 client checks the plugins
	 * it downloads; null when not read yet, empty when the package has none.
	 */
	@JsonIgnore
	private String integrity;

	/**
	 * Id of the trusted key (Weasis release key or package key of the site) whose signature
	 * of the base.json of the package verified when its integrity object was read; empty
	 * when the package is not signed by a trusted key, which the hub then serves unsigned;
	 * null when not read yet.
	 */
	@Schema(description = "Id of the trusted key that signed the base.json of the package, empty when unsigned")
	private String integrityKey;

	/**
	 * SHA-256 of the launcher manifest of the package (weasis.launcher.sha256), which
	 * identifies its launcher set on a Weasis 5 client; null when not read yet, empty when
	 * the package has none.
	 */
	@Schema(description = "SHA-256 of the launcher manifest of the package (weasis.launcher.sha256), from Weasis 5")
	private String launcherSet;

}
