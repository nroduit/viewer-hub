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
import org.viewer.hub.back.service.OverrideConfigService;
import org.viewer.hub.back.service.PackageService;
import org.viewer.hub.back.util.JacksonUtil;

import java.nio.charset.StandardCharsets;
import java.util.List;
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

	@Value("${weasis.config.filename.properties:config.properties}")
	private String weasisConfigFileNameProperties;

	@Value("${weasis.config.filename.json:base.json}")
	private String weasisConfigFileNameJson;

	// Services
	private final OverrideConfigService overrideConfigService;

	private final PackageService packageService;

	/**
	 * Autowired constructor
	 * @param overrideConfigService Service managing override of Weasis configuration
	 * @param packageService Service managing package versions
	 */
	@Autowired
	public OverrideConfigController(final OverrideConfigService overrideConfigService,
			final PackageService packageService) {
		this.overrideConfigService = overrideConfigService;
		this.packageService = packageService;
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
	 * Files a Weasis 5 client looks for beside its base.json (the signature, the command
	 * policy): none is served yet.
	 */
	@GetMapping("/{packageVersionId}/{launchConfigId}/{groupId}/{fileName}")
	public ResponseEntity<Void> retrieveFileBesideTheBaseJson(@PathVariable String fileName) {
		return ResponseEntity.notFound().build();
	}

	private ResponseEntity<byte[]> configurationResponse(Long packageVersionId, Long launchConfigId, Long groupId) {
		// Retrieve the package version entity corresponding to the id in the request
		PackageVersionEntity packageVersionEntity = this.packageService.retrievePackageVersion(packageVersionId);
		if (packageVersionEntity == null) {
			return ResponseEntity.notFound().build();
		}
		boolean shouldUseJsonSerialization = this.packageService.shouldUseJsonParsing(packageVersionEntity);

		// In order to produce a file: add filename header
		HttpHeaders responseHeaders = new HttpHeaders();
		responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=%s".formatted(
				shouldUseJsonSerialization ? this.weasisConfigFileNameJson : this.weasisConfigFileNameProperties));

		// Call service to retrieve the corresponding properties, build properties or
		// json bytes and return the response with headers
		OverrideConfigEntity overrideConfigEntity = this.overrideConfigService.retrieveProperties(packageVersionId,
				launchConfigId, groupId);
		if (overrideConfigEntity == null) {
			return ResponseEntity.notFound().build();
		}
		List<WeasisPropertyEntity> weasisPropertyEntities = overrideConfigEntity.getWeasisPropertyEntities();
		byte[] body = shouldUseJsonSerialization
				? JacksonUtil
					.serializeBaseJson(OverrideConfigEntity.builder().weasisPropertyEntities(weasisPropertyEntities).build(),
							packageVersionEntity.getIntegrity())
					.getBytes(StandardCharsets.UTF_8)
				: weasisPropertyEntities.stream()
					.map(p -> JacksonUtil.customPropertiesSerializer(p,
							new WeasisPropertyEntitySerializer(WeasisPropertyEntity.class), WeasisPropertyEntity.class))
					.collect(Collectors.joining())
					// modify String encoding to ISO-8859-1 for Weasis versions using
					// properties file
					.getBytes(StandardCharsets.ISO_8859_1);
		return new ResponseEntity<>(body, responseHeaders, HttpStatus.OK);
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
