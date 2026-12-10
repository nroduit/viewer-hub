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
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.viewer.hub.back.constant.ApiVersion;
import org.viewer.hub.back.constant.EndPoint;
import org.viewer.hub.back.enums.OperationType;
import org.viewer.hub.back.service.ApplicationPreferenceService;

import java.sql.SQLException;

/**
 * Resource class for Weasis Preferences (application and modules)
 */
@RestController
@RequestMapping(EndPoint.PREFERENCES_PATH)
@Tag(name = "Weasis Preference", description = "API Endpoints for Weasis Preference")
@Validated
@Slf4j
public class PreferenceController {

	// Services
	private final ApplicationPreferenceService applicationPreferenceService;

	// Request params
	private static final String PARAM_USER = "user";

	private static final String PARAM_PROFILE = "profile";

	private static final String PARAM_MODULE = "module";

	@Autowired
	public PreferenceController(final ApplicationPreferenceService applicationPreferenceService) {
		this.applicationPreferenceService = applicationPreferenceService;
	}

	/**
	 * Returns the Weasis application preferences for a given user as well as for a given
	 * Weasis profile
	 * @param user User identifier
	 * @param profile Weasis profile
	 * @return the Weasis application preferences for a given user as well as for a given
	 * Weasis profile
	 */
	@Operation(
			summary = "Returns the Weasis application preferences for a given user as well as for a given Weasis profile",
			description = "Returns the Weasis application preferences for a given user as well as for a given Weasis profile",
			tags = "Weasis Preference")
	@GetMapping(produces = { ApiVersion.V1_TEXT_X_JAVA_PROPERTIES_VALUE })
	// @PreAuthorize("hasAuthority('viewerhub_search')")
	// TODO temporary deactivate security: wait for Weasis to make secured calls
	public ResponseEntity<String> getWeasisPreferences(@RequestParam(PARAM_USER) @NotBlank String user,
			@RequestParam(PARAM_PROFILE) @NotBlank String profile) throws SQLException {
		String preferences = this.applicationPreferenceService.readWeasisPreferences(user, profile, null, false);
		ResponseEntity<String> response = preferences == null || preferences.isEmpty()
				? ResponseEntity.noContent().build() : ResponseEntity.ok(preferences);
		LOG.info("Preferences for user %s, profile %s have been retrieved:\n%s".formatted(user, profile, preferences));
		return response;
	}

	/**
	 * Returns the Weasis module preferences for a given user as well as for a given
	 * Weasis profile and a Weasis module
	 * @param user User identifier
	 * @param profile Weasis profile
	 * @param module Weasis module
	 * @return the Weasis module preferences for a given user as well as for a given
	 * Weasis profile and a Weasis module
	 */
	@Operation(
			summary = "Returns the Weasis module preferences for a given user as well as for a given Weasis profile and a Weasis module",
			description = "Returns the Weasis module preferences for a given user as well as for a given Weasis profile and a Weasis module",
			tags = "Weasis Preference")
	@GetMapping(produces = { ApiVersion.V1_TEXT_PLAIN_VALUE })
	// @PreAuthorize("hasAuthority('viewerhub_search')")
	// TODO temporary deactivate security: wait for Weasis to make secured calls
	public ResponseEntity<String> getWeasisPreferences(@RequestParam(PARAM_USER) @NotBlank String user,
			@RequestParam(PARAM_PROFILE) @NotBlank String profile,
			@RequestParam(value = PARAM_MODULE, required = false) String module) throws SQLException {
		String preferences = this.applicationPreferenceService.readWeasisPreferences(user, profile, module, true);
		ResponseEntity<String> response = preferences == null || preferences.isEmpty()
				? ResponseEntity.noContent().build()
				: ResponseEntity.status(HttpStatus.OK).contentType(MediaType.TEXT_PLAIN).body(preferences);
		LOG.info("Preferences for user %s, profile %s, module %s have been retrieved:\n%s".formatted(user, profile,
				module, preferences));
		return response;
	}

	/**
	 * Updates the Weasis application preferences for a given user as well as for a given
	 * Weasis profile
	 * @param user User identifier
	 * @param profile Weasis Profile
	 * @param preferences Weasis application preferences to store
	 * @return ResponseEntity<String>
	 */
	@Operation(
			summary = "Updates the Weasis application preferences for a given user as well as for a given Weasis profile",
			description = "Updates the Weasis application preferences for a given user as well as for a given Weasis profile",
			tags = "Weasis Preference")
	@PostMapping(consumes = { ApiVersion.V1_TEXT_X_JAVA_PROPERTIES_VALUE })
	// @PreAuthorize("hasAuthority('viewerhub_update')")
	// TODO temporary deactivate security: wait for Weasis to make secured calls
	public ResponseEntity<String> updateWeasisPreferences(@RequestParam(PARAM_USER) @NotBlank String user,
			@RequestParam(PARAM_PROFILE) @NotBlank String profile, @RequestBody @NotBlank String preferences)
			throws SQLException {
		ResponseEntity<String> response = null;
		OperationType operationType = this.saveWeasisPreferences(user, profile, null, preferences);

		if (operationType == OperationType.CREATION) {
			response = ResponseEntity.status(HttpStatus.CREATED).build();
			LOG.info("Preferences for user %s and profile %s have been created".formatted(user, profile));
		}
		else if (operationType == OperationType.UPDATE) {
			response = ResponseEntity.status(HttpStatus.NO_CONTENT).build();
			LOG.info("Preferences for user %s and profile %s have been updated".formatted(user, profile));
		}

		return response;
	}

	/**
	 * Updates a Weasis module preferences for a given user as well as for a given Weasis
	 * profile and a Weasis module
	 * @param user User identifier
	 * @param profile Weasis Profile
	 * @param module Weasis Module
	 * @param preferences Weasis module preferences to store
	 * @return ResponseEntity<String>
	 */
	@Operation(
			summary = "Updates a Weasis module preferences for a given user as well as for a given Weasis profile and a Weasis module",
			description = "Updates a Weasis module preferences for a given user as well as for a given Weasis profile and a Weasis module",
			tags = "Weasis Preference")
	@PostMapping(consumes = { ApiVersion.V1_TEXT_PLAIN_VALUE })
	// @PreAuthorize("hasAuthority('viewerhub_update')")
	// TODO temporary deactivate security: wait for Weasis to make secured calls
	public ResponseEntity<String> updateWeasisPreferences(@RequestParam(PARAM_USER) @NotBlank String user,
			@RequestParam(PARAM_PROFILE) @NotBlank String profile,
			@RequestParam(value = PARAM_MODULE, required = false) String module,
			@RequestBody @NotBlank String preferences) throws SQLException {
		ResponseEntity<String> response = null;
		OperationType operationType = this.saveWeasisPreferences(user, profile, module, preferences);

		if (operationType == OperationType.CREATION) {
			response = ResponseEntity.status(HttpStatus.CREATED).build();
			LOG.info("Preferences for user %s,profile %s and module %s have been created".formatted(user, profile,
					module));
		}
		else if (operationType == OperationType.UPDATE) {
			response = ResponseEntity.noContent().build();
			LOG.info("Preferences for user %s,profile %s and module %s have been updated".formatted(user, profile,
					module));
		}

		return response;
	}

	/**
	 * Create or update the preferences. If a concurrent request inserted the same
	 * preference in the meantime (unique constraint violated), the transaction is rolled
	 * back and the operation is retried once in a new transaction, which then updates the
	 * existing row.
	 */
	private OperationType saveWeasisPreferences(String user, String profile, String module, String preferences)
			throws SQLException {
		try {
			return this.applicationPreferenceService.updateWeasisPreferences(user, profile, module, preferences);
		}
		catch (DataIntegrityViolationException e) {
			LOG.warn("Concurrent preference creation for user {}, profile {} and module {}: retrying", user, profile,
					module);
			return this.applicationPreferenceService.updateWeasisPreferences(user, profile, module, preferences);
		}
	}

}
