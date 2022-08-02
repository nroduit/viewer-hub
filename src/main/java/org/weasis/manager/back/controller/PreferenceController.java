package org.weasis.manager.back.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.sql.SQLException;
import java.time.Instant;
import javax.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.enums.OperationType;
import org.weasis.manager.back.service.ApplicationPreferenceService;
import org.weasis.manager.back.util.MDCUtil;

/**
 * Resource class for Weasis Preferences (application and modules)
 */
@RestController
@RequestMapping(EndPoint.PREFERENCES_PATH)
@Tag(name = "Weasis Preference", description = "API Endpoints for Weasis Preference")
@Validated
public class PreferenceController {

	private static final Logger LOGGER = LoggerFactory.getLogger(PreferenceController.class);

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

	@Operation(
			summary = "Returns the Weasis application preferences for a given user as well as for a given Weasis profile",
			description = "Returns the Weasis application preferences for a given user as well as for a given Weasis profile",
			tags = "Weasis Preference")
	/**
	 * Returns the Weasis application preferences for a given user as well as for a given
	 * Weasis profile
	 * @param user User identifier
	 * @param profile Weasis profile
	 * @return the Weasis application preferences for a given user as well as for a given
	 * Weasis profile
	 */
	@GetMapping(produces = { "text/x-java-properties" })
	public ResponseEntity<String> getWeasisPreferences(@RequestParam(value = PARAM_USER, required = false) String user,
			@RequestParam(value = PARAM_PROFILE, required = false) String profile) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("getWeasisPreferences", null, null, user, profile); // TODO
																					// read
																					// User-Agent
																					// and
																					// IP
																					// of
																					// client
		ResponseEntity<String> response;

		// Check the validity of the request
		boolean userIsEmpty = user == null || user.trim().isEmpty();
		boolean profileIsEmpty = profile == null || profile.trim().isEmpty();

		if (userIsEmpty && profileIsEmpty) {
			response = ResponseEntity.badRequest().build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, "Bad Request", null);
			return response;
		}

		try {
			String preferences = applicationPreferenceService.readWeasisPreferences(user, profile, null, false);
			response = preferences == null || preferences.isEmpty() ? ResponseEntity.noContent().build()
					: ResponseEntity.ok(preferences);

			MDCUtil.endWSLogging(tStart, true, LOGGER, "", null);
		}
		catch (SQLException e) {
			response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
		}

		return response;
	}

	@Operation(
			summary = "Returns the Weasis module preferences for a given user as well as for a given Weasis profile and a Weasis module",
			description = "Returns the Weasis module preferences for a given user as well as for a given Weasis profile and a Weasis module",
			tags = "Weasis Preference")
	/**
	 * Returns the Weasis module preferences for a given user as well as for a given
	 * Weasis profile and a Weasis module
	 * @param user User identifier
	 * @param profile Weasis profile
	 * @param module Weasis module
	 * @return the Weasis module preferences for a given user as well as for a given
	 * Weasis profile and a Weasis module
	 */
	@GetMapping(produces = { MediaType.APPLICATION_XML_VALUE })
	public ResponseEntity<String> getWeasisPreferences(@RequestParam(value = PARAM_USER, required = false) String user,
			@RequestParam(value = PARAM_PROFILE, required = false) String profile,
			@RequestParam(value = PARAM_MODULE, required = false) String module) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("getWeasisPreferences", null, null, user, profile, module); // TODO
																							// read
																							// User-Agent
																							// and
																							// IP
																							// of
																							// client
		ResponseEntity<String> response;

		// Check the validity of the request
		boolean userIsEmpty = user == null || user.trim().isEmpty();
		boolean profileIsEmpty = profile == null || profile.trim().isEmpty();
		boolean moduleIsEmpty = module == null || module.trim().isEmpty();

		if (userIsEmpty && profileIsEmpty && moduleIsEmpty) {
			response = ResponseEntity.badRequest().build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, "Bad Request", null);
			return response;
		}

		try {
			String preferences = applicationPreferenceService.readWeasisPreferences(user, profile, module, true);

			response = preferences == null || preferences.isEmpty() ? ResponseEntity.noContent().build()
					: ResponseEntity.status(HttpStatus.OK).contentType(MediaType.TEXT_PLAIN).body(preferences);

			MDCUtil.endWSLogging(tStart, true, LOGGER, "", null);
		}
		catch (SQLException e) {
			response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
		}
		return response;
	}

	@Operation(
			summary = "Updates the Weasis application preferences for a given user as well as for a given Weasis profile",
			description = "Updates the Weasis application preferences for a given user as well as for a given Weasis profile",
			tags = "Weasis Preference")
	/**
	 * Updates the Weasis application preferences for a given user as well as for a given
	 * Weasis profile
	 * @param user User identifier
	 * @param profile Weasis Profile
	 * @param is Weasis application preferences to store
	 * @return ResponseEntity<String>
	 */
	@PostMapping(consumes = { "text/x-java-properties" })
	public ResponseEntity<String> updateWeasisPreferences(
			@RequestParam(value = PARAM_USER, required = false) String user,
			@RequestParam(value = PARAM_PROFILE, required = false) String profile,
			@RequestBody @NotBlank String preferences) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("updateWeasisPreferences", null, null, user, profile); // TODO
																						// read
																						// User-Agent
																						// and
																						// IP
																						// of
																						// client
		ResponseEntity<String> response = null;

		// Check the validity of the request
		boolean userIsEmpty = user == null || user.trim().isEmpty();
		boolean profileIsEmpty = profile == null || profile.trim().isEmpty();

		if (userIsEmpty && profileIsEmpty) {
			response = ResponseEntity.badRequest().build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, "Bad Request", null);
			return response;
		}

		try {
			OperationType operationType = applicationPreferenceService.updateWeasisPreferences(user, profile, null,
					preferences);

			if (operationType == OperationType.CREATION) {
				response = ResponseEntity.status(HttpStatus.CREATED).build();
			}
			else if (operationType == OperationType.UPDATE) {
				response = ResponseEntity.status(HttpStatus.NO_CONTENT).build();
			}

			MDCUtil.endWSLogging(tStart, true, LOGGER, "", null);
		}
		catch (SQLException e) {
			response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
		}

		return response;
	}

	@Operation(
			summary = "Updates a Weasis module preferences for a given user as well as for a given Weasis profile and a Weasis module",
			description = "Updates a Weasis module preferences for a given user as well as for a given Weasis profile and a Weasis module",
			tags = "Weasis Preference")
	/**
	 * Updates a Weasis module preferences for a given user as well as for a given Weasis
	 * profile and a Weasis module
	 * @param user User identifier
	 * @param profile Weasis Profile
	 * @param module Weasis Module
	 * @param is Weasis module preferences to store
	 * @return ResponseEntity<String>
	 */
	@PostMapping(consumes = { MediaType.APPLICATION_XML_VALUE })
	public ResponseEntity<String> updateWeasisPreferences(
			@RequestParam(value = PARAM_USER, required = false) String user,
			@RequestParam(value = PARAM_PROFILE, required = false) String profile,
			@RequestParam(value = PARAM_MODULE, required = false) String module,
			@RequestBody String preferences) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("updateWeasisPreferences", null, null, user, profile, module); // TODO
																								// read
																								// User-Agent
																								// and
																								// IP
																								// of
																								// client
		ResponseEntity<String> response = null;

		// Check the validity of the request
		boolean userIsEmpty = user == null || user.trim().isEmpty();
		boolean profileIsEmpty = profile == null || profile.trim().isEmpty();
		boolean moduleIsEmpty = module == null || module.trim().isEmpty();

		if (userIsEmpty && profileIsEmpty && moduleIsEmpty) {
			response = ResponseEntity.badRequest().build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, "Bad Request", null);
			return response;
		}

		try {
			OperationType operationType = applicationPreferenceService.updateWeasisPreferences(user, profile, module,
					preferences);

			if (operationType == OperationType.CREATION) {
				response = ResponseEntity.status(HttpStatus.CREATED).build();
			}
			else if (operationType == OperationType.UPDATE) {
				response = ResponseEntity.noContent().build();
			}

			MDCUtil.endWSLogging(tStart, true, LOGGER, "", null);
		}
		catch (SQLException e) {
			response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
		}

		return response;
	}

}
