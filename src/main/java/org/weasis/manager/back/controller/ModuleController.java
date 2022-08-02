package org.weasis.manager.back.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.sql.SQLException;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.model.WeasisModules;
import org.weasis.manager.back.service.ModuleService;
import org.weasis.manager.back.util.MDCUtil;

/**
 * Resource class for Weasis Modules
 */
@RestController
@RequestMapping(EndPoint.MODULES_PATH)
@Tag(name = "Weasis Module", description = "API Endpoints for Weasis Module")
@Validated
public class ModuleController {

	private static final Logger LOGGER = LoggerFactory.getLogger(ModuleController.class);

	// Services
	private final ModuleService moduleService;

	// Request params
	private static final String PARAM_USER = "user";

	private static final String PARAM_PROFILE = "profile";

	@Autowired
	public ModuleController(final ModuleService moduleService) {
		this.moduleService = moduleService;
	}

	@Operation(summary = "Returns the list of all Weasis Modules found for a User and a Weasis Profile",
			description = "Returns the list of all Weasis Modules found for a User and a Weasis Profile",
			tags = "Weasis Module")
	/**
	 * Returns the list of all Weasis Modules found for a User and a Weasis Profile
	 * @param user User identifier
	 * @param profile Weasis profile
	 * @return the list of all Weasis Modules found for a User and a Weasis Profile
	 */
	@GetMapping(produces = { MediaType.APPLICATION_XML_VALUE })
	public ResponseEntity<WeasisModules> getWeasisModules(
			@RequestParam(value = PARAM_USER, required = false) String user,
			@RequestParam(value = PARAM_PROFILE, required = false) String profile) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("getWeasisModules", null, null, user, profile); // TODO
																				// read
																				// User-Agent
																				// and IP
																				// of
																				// client
		ResponseEntity<WeasisModules> response;

		// Check the validity of the request
		boolean userIsEmpty = user == null || user.trim().isEmpty();
		boolean profileIsEmpty = profile == null || profile.trim().isEmpty();

		if (userIsEmpty && profileIsEmpty) {
			response = ResponseEntity.badRequest().build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, "Bad Request", null);
			return response;
		}

		try {
			WeasisModules weasisModules = new WeasisModules(moduleService.readWeasisModules(user, profile));
			response = weasisModules.getWeasisModules().isEmpty() ? ResponseEntity.noContent().build()
					: ResponseEntity.ok(weasisModules);

			MDCUtil.endWSLogging(tStart, true, LOGGER, "", null);
		}
		catch (SQLException e) {
			response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
		}
		return response;
	}

}
