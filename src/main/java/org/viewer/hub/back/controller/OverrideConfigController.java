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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.viewer.hub.back.constant.ApiVersion;
import org.viewer.hub.back.constant.EndPoint;
import org.viewer.hub.back.constant.PropertiesFileName;
import org.viewer.hub.back.entity.OverrideConfigEntity;
import org.viewer.hub.back.entity.PackageVersionEntity;
import org.viewer.hub.back.entity.WeasisPropertyEntity;
import org.viewer.hub.back.entity.serializer.WeasisPropertyEntitySerializer;
import org.viewer.hub.back.security.ConfigurationSigner;
import org.viewer.hub.back.service.OverrideConfigService;
import org.viewer.hub.back.security.ConfigurationTrust;
import org.viewer.hub.back.service.PackageService;
import org.viewer.hub.back.service.PackageService.SignedPackage;
import org.viewer.hub.back.util.JacksonUtil;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.time.Instant;
import java.time.Duration;
import java.util.stream.Collectors;

/**
 * Controller managing override of Weasis configuration
 */
@RestController
@RequestMapping(EndPoint.OVERRIDE_CONFIG_PATH)
@Tag(name = "Override config", description = "API Endpoints for managing override of Weasis configuration")
@Slf4j
@Validated
@RefreshScope
public class OverrideConfigController {

	private static final String SIGNATURE_EXTENSION = ".sig";

	@Value("${weasis.config.filename.properties:config.properties}")
	private String weasisConfigFileNameProperties;

	@Value("${weasis.config.filename.json:base.json}")
	private String weasisConfigFileNameJson;

	// Services
	private final OverrideConfigService overrideConfigService;

	private final PackageService packageService;

	private final ConfigurationSigner configurationSigner;

	/** How long the bytes served are kept for the signature asked after them */
	private static final Duration SERVED_KEPT = Duration.ofMinutes(2);

	private static final int SERVED_MAX = 10_000;

	private final Map<String, Served> served = new ConcurrentHashMap<>();

	/**
	 * Autowired constructor
	 * @param overrideConfigService Service managing override of Weasis configuration
	 * @param packageService Service managing package versions
	 * @param configurationSigner Signs the configuration with the site key
	 */
	@Autowired
	public OverrideConfigController(final OverrideConfigService overrideConfigService,
			final PackageService packageService, final ConfigurationSigner configurationSigner) {
		this.overrideConfigService = overrideConfigService;
		this.packageService = packageService;
		this.configurationSigner = configurationSigner;
	}

	@Operation(summary = "Retrieve the configuration properties",
			description = "Retrieve the configuration properties in props or json format ")
	@GetMapping(value = "/properties",
			produces = { ApiVersion.V1_TEXT_PLAIN_VALUE, ApiVersion.V1_APPLICATION_JSON_VALUE })
	// @PreAuthorize("hasAuthority('viewerhub_search')")
	// TODO temporary deactivate security: wait for Weasis to make secured calls
	public ResponseEntity<byte[]> retrieveConfigurationProperties(@RequestParam @NotNull Long packageVersionId,
			@RequestParam(required = false) Long launchConfigId, @RequestParam(required = false) Long groupId) {
		return this.configurationResponse(packageVersionId, launchConfigId, groupId);
	}

	/**
	 * The configuration of a Weasis 5 client: the same content at an address ending with
	 * base.json, so that the signature the client asks beside it (base.json.sig) is a
	 * plain file name.
	 */
	@Operation(summary = "Retrieve the base.json of a Weasis 5 client",
			description = "Retrieve the configuration with the integrity object of its package")
	@GetMapping(value = "/{packageVersionId}/{launchConfigId}/{groupId}/" + PropertiesFileName.BASE_JSON_FILENAME,
			produces = { ApiVersion.V1_APPLICATION_JSON_VALUE })
	// TODO temporary deactivate security: wait for Weasis to make secured calls
	public ResponseEntity<byte[]> retrieveBaseJson(@PathVariable Long packageVersionId,
			@PathVariable Long launchConfigId, @PathVariable Long groupId) {
		return this.configurationResponse(packageVersionId, launchConfigId, groupId);
	}

	/**
	 * The signature of the base.json above by the site key: the same bytes are built again
	 * and signed (Ed25519 signatures are deterministic); not found without a site key, when
	 * the base.json of the package in S3 is not signed by a trusted key (Weasis release key
	 * or package key of the site), or when the group adds a property or changes one that
	 * decides the code or the trust of the client (ConfigurationTrust): the hub never
	 * vouches for what it has no reason to trust, whatever the database holds.
	 */
	@Operation(summary = "Retrieve the signature of the base.json of a Weasis 5 client",
			description = "Detached Ed25519 signature by the site key, as <keyId>:<base64>")
	@GetMapping(value = "/{packageVersionId}/{launchConfigId}/{groupId}/" + PropertiesFileName.BASE_JSON_FILENAME
			+ SIGNATURE_EXTENSION, produces = MediaType.TEXT_PLAIN_VALUE)
	// TODO temporary deactivate security: wait for Weasis to make secured calls
	public ResponseEntity<String> retrieveBaseJsonSignature(@PathVariable Long packageVersionId,
			@PathVariable Long launchConfigId, @PathVariable Long groupId) {
		if (!this.configurationSigner.isEnabled()) {
			return ResponseEntity.notFound().build();
		}
		return this.recentlyServed(packageVersionId, launchConfigId, groupId)
			.or(() -> this.configurationBytes(packageVersionId, launchConfigId, groupId))
			.filter(ConfigurationBytes::json)
			// Only a package signed by a trusted key, whose group changes nothing that decides
			// the code or the trust of the client
			.filter(ConfigurationBytes::trustedPackage)
			.flatMap(configuration -> this.configurationSigner.sign(configuration.bytes()))
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.notFound().build());
	}

	/**
	 * Other files a Weasis 5 client looks for beside its base.json (the command policy):
	 * none is served.
	 */
	@GetMapping("/{packageVersionId}/{launchConfigId}/{groupId}/{fileName}")
	public ResponseEntity<Void> retrieveFileBesideTheBaseJson(@PathVariable String fileName) {
		return ResponseEntity.notFound().build();
	}

	/**
	 * The bytes served last for a configuration, for a short while: the client asks the
	 * signature right after the base.json, so it is signed on the same bytes even when the
	 * expiry turned in between.
	 */
	private Optional<ConfigurationBytes> recentlyServed(Long packageVersionId, Long launchConfigId, Long groupId) {
		Served served = this.served.get(servedKey(packageVersionId, launchConfigId, groupId));
		if (served == null || served.at().plus(SERVED_KEPT).isBefore(Instant.now())) {
			return Optional.empty();
		}
		return Optional.of(served.configuration());
	}

	private static String servedKey(Long packageVersionId, Long launchConfigId, Long groupId) {
		return packageVersionId + "/" + launchConfigId + "/" + groupId;
	}

	private record Served(ConfigurationBytes configuration, Instant at) {
	}

	private ResponseEntity<byte[]> configurationResponse(Long packageVersionId, Long launchConfigId, Long groupId) {
		return this.configurationBytes(packageVersionId, launchConfigId, groupId).map(configuration -> {
			if (configuration.json() && this.configurationSigner.isEnabled()) {
				if (this.served.size() > SERVED_MAX) {
					this.served.clear();
				}
				this.served.put(servedKey(packageVersionId, launchConfigId, groupId),
						new Served(configuration, Instant.now()));
			}
			// In order to produce a file: add filename header
			HttpHeaders responseHeaders = new HttpHeaders();
			responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=%s".formatted(
					configuration.json() ? this.weasisConfigFileNameJson : this.weasisConfigFileNameProperties));
			return new ResponseEntity<>(configuration.bytes(), responseHeaders, HttpStatus.OK);
		}).orElseGet(() -> ResponseEntity.notFound().build());
	}

	/**
	 * The served configuration, in json or properties format depending on the package
	 * version. The properties are in a fixed order (by id), so that the same
	 * configuration always gives the same bytes and its signature can be built again.
	 */
	private Optional<ConfigurationBytes> configurationBytes(Long packageVersionId, Long launchConfigId,
			Long groupId) {
		PackageVersionEntity packageVersionEntity = this.packageService.retrievePackageVersion(packageVersionId);
		if (packageVersionEntity == null) {
			return Optional.empty();
		}
		OverrideConfigEntity overrideConfigEntity = this.overrideConfigService.retrieveProperties(packageVersionId,
				launchConfigId, groupId);
		if (overrideConfigEntity == null) {
			return Optional.empty();
		}
		List<WeasisPropertyEntity> weasisPropertyEntities = overrideConfigEntity.getWeasisPropertyEntities()
			.stream()
			.sorted(Comparator.comparing(WeasisPropertyEntity::getId, Comparator.nullsLast(Comparator.naturalOrder())))
			.toList();
		if (this.packageService.shouldUseJsonParsing(packageVersionEntity)) {
			// The package as signed, read from S3: the database is not trusted for what is signed
			Optional<SignedPackage> signedPackage = this.packageService.retrieveSignedPackage(packageVersionEntity);
			String integrity = signedPackage.map(SignedPackage::integrity).orElse(packageVersionEntity.getIntegrity());
			boolean signable = signedPackage.filter(SignedPackage::isSigned).map(p -> {
				Optional<String> why = ConfigurationTrust.whyNotSigned(p.properties(), weasisPropertyEntities);
				why.ifPresent(reason -> LOG.debug("The configuration {}/{}/{} is served unsigned: {}", packageVersionId,
						launchConfigId, groupId, reason));
				return why.isEmpty();
			}).orElse(false);
			if (signable && this.configurationSigner.isEnabled()) {
				// What the hub signs expires, so that a captured configuration is not replayed
				integrity = JacksonUtil.integrityWithExpiry(integrity, this.configurationSigner.expiry(Instant.now()));
			}
			ConfigurationBytes configuration = new ConfigurationBytes(JacksonUtil
				.serializeBaseJson(OverrideConfigEntity.builder().weasisPropertyEntities(weasisPropertyEntities).build(),
						integrity)
				.getBytes(StandardCharsets.UTF_8), true, signable);
			return Optional.of(configuration);
		}
		return Optional.of(new ConfigurationBytes(weasisPropertyEntities.stream()
			.map(p -> JacksonUtil.customPropertiesSerializer(p,
					new WeasisPropertyEntitySerializer(WeasisPropertyEntity.class), WeasisPropertyEntity.class))
			.collect(Collectors.joining())
			// modify String encoding to ISO-8859-1 for Weasis versions using properties
			// file
			.getBytes(StandardCharsets.ISO_8859_1), false, false));
	}

	private record ConfigurationBytes(byte[] bytes, boolean json, boolean trustedPackage) {
	}


	/**
	 * A Weasis 5 client looks for site files beside the configuration it was given (its
	 * command policy, the signature of the configuration). None is served here: answer
	 * that plainly, instead of the page of the application.
	 */
	@GetMapping("/{fileName:.+\\.(?:json|sig)}")
	public ResponseEntity<Void> retrieveFileBesideTheConfiguration(@PathVariable String fileName) {
		return ResponseEntity.notFound().build();
	}

	/**
	 * The same client asks for the signature of a configuration by adding ".sig" to its
	 * address, which here ends with a numeric parameter: an identifier that is not a
	 * number names nothing, so the answer is "not found" and not an error page.
	 */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<Void> handleUnreadableIdentifier(MethodArgumentTypeMismatchException e) {
		return ResponseEntity.notFound().build();
	}

}
