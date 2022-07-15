package org.weasis.manager.back.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.LaunchEntity;
import org.weasis.manager.back.entity.LaunchPreferredEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.model.ErrorMessage;
import org.weasis.manager.back.model.Launches;
import org.weasis.manager.back.service.LaunchPreferenceService;
import org.weasis.manager.back.service.TargetService;
import org.weasis.manager.back.util.InetUtil;
import org.weasis.manager.back.util.MDCUtil;
import org.weasis.manager.back.util.SpringDocUtil;

/**
 * Controller class for Weasis Preferred launch Protocol : weasis:// OR jnlp://
 */
@RestController
@RequestMapping(EndPoint.PREFERENCES_PATH)
@Tag(name = "Launch Preference", description = "API Endpoints for Launch Preference")
public class LaunchPreferenceController {

	private static final Logger LOGGER = LoggerFactory.getLogger(LaunchPreferenceController.class);

	static final String VIEWER_LAUNCH = "viewer";
	static final String JNLP_LAUNCH = "jnlp";
	static final String WEASIS_LAUNCH = "weasis";

	static final List<String> launchPrefList = Arrays.asList(VIEWER_LAUNCH, JNLP_LAUNCH, WEASIS_LAUNCH);

	static final String PARAM_USER = "user";
	static final String PARAM_HOST = "host";
	static final String PARAM_EXT_CFG = "ext-cfg";

	private static final String PARAM_CONFIG = "config";

	private static final String PARAM_LAUNCH_CONFIG_NAME = "launchConfigName";

	private static final String PARAM_LAUNCH_PREFERED_NAME = "launchPreferedName";

	private static final String PARAM_GROUP_NAME = "groupName";

	static final String HOST_PARAM_BYPASS_VALUE = "unknown"; // when equals hostParam then
																// host

	static final String LAUNCH_HEADER = "launch";
	static final String LAUNCH_FROM_HEADER = "from";

	static final String IS_NATIVE_REQUEST_HEADER = "native";

	static final String LAUNCH_PREFERED_NAME = "launch";
	static final String DEFAULT_CONFIG = "default";

	private final String PARAM_PREFERED_TYPE = "preferedType";

	private final String REQUEST_ALL = "all";

	//////////////////////////////////////////////////////////////////////////////

	private static final UnaryOperator<String> hostWithoutPrefix = s -> s.replaceFirst("^(?i)host_", "");

	private static final UnaryOperator<String> hostWithPrefix = s -> "host_" + hostWithoutPrefix.apply(s);

	private static final Function<String, Optional<String>> optionalValidParam = str -> Optional.ofNullable(str)
			.map(String::trim).filter(s -> !(s.isEmpty())).map(String::toLowerCase);

	private static final UnaryOperator<String> validLaunchPref = str -> optionalValidParam.apply(str)
			.filter(launchPrefList::contains).orElse(null);

	//////////////////////////////////////////////////////////////////////////////

	// Result
	private static final String RESULT_DELETED = "deleted";

	// Services
	private final LaunchPreferenceService launchPreferenceService;

	private final TargetService targetService;

	/**
	 * Autowired constructor
	 * @param launchPreferenceService Launch Preference Service
	 * @param targetService Target Service
	 */
	@Autowired
	public LaunchPreferenceController(LaunchPreferenceService launchPreferenceService, TargetService targetService) {
		this.launchPreferenceService = launchPreferenceService;
		this.targetService = targetService;
	}

	@Operation(summary = "Retrieve all the Launches depending on user/host/config",
			description = SpringDocUtil.descriptionLaunchesByUserHostConfig, tags = "Launch Preference")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Retrieve the Launches by requested prefered",
					content = @Content(array = @ArraySchema(schema = @Schema(implementation = Launches.class)),
							examples = @ExampleObject(
									value = SpringDocUtil.exObjValRespGetLaunchesByRequestedPrefered))),
			@ApiResponse(responseCode = "204", description = "No Content"),
			@ApiResponse(responseCode = "400", description = "Bad request",
					content = @Content(schema = @Schema(implementation = ErrorMessage.class))) })
	/**
	 * Retrieve the Launches depending on user/host/config or for config default if no
	 * config requested
	 * <p>
	 * - No filter on Prefered type: all by default
	 * @param userParam User
	 * @param hostParam Host
	 * @param configParam Config
	 * @param request HttpRequest
	 * @return the launches found
	 */
	@GetMapping(value = { "/launch" }, produces = { MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> retrieveLaunches(@RequestParam(value = PARAM_USER, required = false) String userParam,
			@RequestParam(value = PARAM_HOST, required = false) String hostParam,
			@RequestParam(value = PARAM_CONFIG, required = false) String configParam,
			// ServerHttpRequest request) {
			HttpServletRequest request) {
		return retrieveLaunchesByUserHostConfigPreferedType(REQUEST_ALL, userParam, hostParam, configParam, request);
	}

	@Operation(summary = "Retrieve the Launches depending on user/host/config/preferedType",
			description = SpringDocUtil.descriptionLaunchesByUserHostConfigPrefered, tags = "Launch Preference")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Retrieve the Launches by requested prefered",
					content = @Content(array = @ArraySchema(schema = @Schema(implementation = Launches.class)),
							examples = @ExampleObject(
									value = SpringDocUtil.exObjValRespGetLaunchesByRequestedPrefered))),
			@ApiResponse(responseCode = "204", description = "No Content"),
			@ApiResponse(responseCode = "400", description = "Bad request",
					content = @Content(schema = @Schema(implementation = ErrorMessage.class))) })
	/**
	 * Retrieve the Launches by requested prefered: retrieve the launches for the config
	 * in parameter or for config default if no config requested
	 * <p>
	 * - Prefered type: all => retrieve all the prefered - Prefered type: specific
	 * prefered type => retrieve the specific prefered
	 * @param preferedTypeParam Prefered type
	 * @param userParam User
	 * @param hostParam Host
	 * @param configParam Config
	 * @param request HttpRequest
	 * @return the launches found
	 */
	@GetMapping(value = { "/launch/{preferedType}" },
			produces = { MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> retrieveLaunchesByRequestedPrefered(
			@PathVariable(value = PARAM_PREFERED_TYPE) String preferedTypeParam,
			@RequestParam(value = PARAM_USER, required = false) String userParam,
			@RequestParam(value = PARAM_HOST, required = false) String hostParam,
			@RequestParam(value = PARAM_CONFIG, required = false) String configParam,
			// ServerHttpRequest request) {
			HttpServletRequest request) {
		return retrieveLaunchesByUserHostConfigPreferedType(preferedTypeParam, userParam, hostParam, configParam,
				request);
	}

	/**
	 * Retrieve the Launches by requested prefered: retrieve the launches for the config
	 * in parameter or for config default if no config requested
	 * <p>
	 * - Prefered type: all => retrieve all the prefered - Prefered type: specific
	 * prefered type => retrieve the specific prefered
	 * @param preferedTypeParam Prefered type
	 * @param userParam User
	 * @param hostParam Host
	 * @param configParam Config
	 * @param request HttpRequest
	 * @return the launches found
	 */
	private ResponseEntity<Object> retrieveLaunchesByUserHostConfigPreferedType(String preferedTypeParam,
			String userParam, String hostParam, String configParam,
			// ServerHttpRequest request) {
			HttpServletRequest request) {
		Instant tStart = Instant.now();

		// Get params user / host / config (for config if not existing: we take default
		// config)
		String user = optionalValidParam.apply(userParam).orElse(null);
		String host = InetUtil.getClientHost(request, optionalValidParam.apply(hostParam).map(hostWithoutPrefix),
				HOST_PARAM_BYPASS_VALUE);
		String launchConfig = optionalValidParam.apply(configParam).orElse(DEFAULT_CONFIG);
		// Prefered type corresponding to the specific prefered type requested or if
		// "all": all prefered types
		// corresponding to the config requested
		String preferedType = optionalValidParam.apply(preferedTypeParam).orElse(REQUEST_ALL);

		MDCUtil.startWSLogging("retrieveLaunchesByUserHostConfigPreferedType", null, null, user, host, launchConfig,
				preferedType);

		ResponseEntity<Object> responseEntity;
		try {
			if (checkCaseUserHostNotPresentInDb(user, host)) {
				// Case user or host not existing in database
				responseEntity = ResponseEntity.noContent().build();
			}
			else if (host == null && user == null) {
				// Case no user and host has not be resolved
				responseEntity = ResponseEntity.status(HttpStatus.BAD_REQUEST)
						.body(new ErrorMessage("User is null and host has not been resolved"));
			}
			else {
				// retrieve the launches: case all => param null, param preferedType
				// otherwise
				List<LaunchEntity> launches = launchPreferenceService
						.retrieveLaunchesByHostUserConfigPreferedTypeOrderByTargets(host, user, launchConfig,
								Objects.equals(REQUEST_ALL, preferedType) ? null : preferedType);
				responseEntity = ResponseEntity.status(HttpStatus.OK).body(new Launches(launches));
			}
		}
		catch (Exception e) {
			responseEntity = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
		}

		MDCUtil.endWSLogging(tStart, true, LOGGER, "", null);
		return responseEntity;
	}

	@Operation(summary = "Retrieve the Launches for a group", description = SpringDocUtil.descriptionLaunchesForAGroup,
			tags = "Launch Preference")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Retrieve the Launches for a group",
					content = @Content(array = @ArraySchema(schema = @Schema(implementation = Launches.class)),
							examples = @ExampleObject(value = SpringDocUtil.exObjValRespGetGroupLaunches))),
			@ApiResponse(responseCode = "400", description = "Bad request",
					content = @Content(schema = @Schema(implementation = ErrorMessage.class))) })
	/**
	 * Retrieve the group launches
	 * @param groupNameParam Group name
	 * @param configParam Launch Config name
	 * @return launches found for the group
	 */
	@GetMapping(value = { "/launch/group/{groupName}" }, produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> retrieveGroupLaunches(@PathVariable(value = PARAM_GROUP_NAME) String groupNameParam,
			@RequestParam(value = PARAM_CONFIG, required = false) String configParam) {
		Instant tStart = Instant.now();
		// Get param config
		String launchConfigName = optionalValidParam.apply(configParam).orElse(null);
		MDCUtil.startWSLogging("retrieveGroupLaunches", null, null, groupNameParam, launchConfigName);

		ResponseEntity<Object> responseEntity;
		try {
			if (groupNameParam == null) {
				// Case group name is null
				responseEntity = ResponseEntity.status(HttpStatus.BAD_REQUEST)
						.body(new ErrorMessage("Group name missing"));
				MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
			}
			else {
				// retrieve the group
				TargetEntity group = targetService.retrieveTargetByName(groupNameParam);

				if (group == null || (Objects.equals(group.getType(), TargetType.HOST)
						|| (Objects.equals(group.getType(), TargetType.USER)))) {
					// Group is not existing or group name is not a group
					responseEntity = ResponseEntity.status(HttpStatus.BAD_REQUEST)
							.body(new ErrorMessage("Group is not existing or group name is not a group"));
					MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
				}
				else {
					// Retrieve the launches for the group
					responseEntity = ResponseEntity.status(HttpStatus.OK)
							.body(launchPreferenceService.retrieveGroupLaunches(group, launchConfigName));
					MDCUtil.endWSLogging(tStart, true, LOGGER, null, null);
				}
			}
		}
		catch (Exception e) {
			responseEntity = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
		}

		return responseEntity;
	}

	@Operation(summary = "Retrieve all the launch prefered", description = "Retrieve all the launch prefered",
			tags = "Launch Preference")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Retrieve all the launch prefered",
			content = @Content(array = @ArraySchema(schema = @Schema(implementation = LaunchPreferredEntity.class)),
					examples = @ExampleObject(value = SpringDocUtil.exObjValRespLaunchPrefered))) })
	/**
	 * Retrieve all the launch prefered
	 * @return launch prefered found
	 */
	@GetMapping(value = { "/launch_prefered" }, produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> retrieveLaunchPrefered() {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("retrieveLaunchPrefered", null, null);

		ResponseEntity<Object> responseEntity;
		try {
			responseEntity = ResponseEntity.ok(launchPreferenceService.retrieveLaunchPrefered(null));
			MDCUtil.endWSLogging(tStart, true, LOGGER, null, null);
		}
		catch (Exception e) {
			responseEntity = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
		}

		return responseEntity;
	}

	@Operation(summary = "Retrieve launch prefered filtered by the prefered type in parameter",
			description = "Retrieve launch prefered filtered by the prefered type in parameter. Check that the prefered type has been filled and exists",
			tags = "Launch Preference")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200",
					description = "Retrieve launch prefered filtered by the prefered type in parameter",
					content = @Content(
							array = @ArraySchema(schema = @Schema(implementation = LaunchPreferredEntity.class)),
							examples = @ExampleObject(value = SpringDocUtil.exObjValRespLaunchPreferedSpecific))),
			@ApiResponse(responseCode = "400", description = "Bad request",
					content = @Content(schema = @Schema(implementation = ErrorMessage.class))) })
	/**
	 * Retrieve the launch prefered depending on the prefered type in parameter
	 * @param preferedTypeParam Prefered type
	 * @return launch prefered found
	 */
	@GetMapping(value = { "/launch_prefered/{preferedType}" }, produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> retrieveLaunchPreferedByPreferedType(
			@PathVariable(value = PARAM_PREFERED_TYPE) String preferedTypeParam) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("retrieveLaunchPreferedByPreferedType", null, null);

		ResponseEntity<Object> responseEntity;
		try {
			if (preferedTypeParam == null || Objects.equals(preferedTypeParam.trim(), "")
					|| !launchPreferenceService.existLaunchPreferedPreferedType(preferedTypeParam)) {
				// Case prefered type not filled or not existing
				responseEntity = ResponseEntity.badRequest()
						.body(new ErrorMessage("Prefered type not filled or not existing"));
				MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
			}
			else {
				responseEntity = ResponseEntity.ok(launchPreferenceService.retrieveLaunchPrefered(preferedTypeParam));
				MDCUtil.endWSLogging(tStart, true, LOGGER, null, null);
			}
		}
		catch (Exception e) {
			responseEntity = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
		}

		return responseEntity;
	}

	@Operation(summary = "Retrieve all the launch config", description = "Retrieve all the launch config",
			tags = "Launch Preference")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Retrieve all the launch config",
			content = @Content(array = @ArraySchema(schema = @Schema(implementation = LaunchConfigEntity.class)),
					examples = @ExampleObject(value = SpringDocUtil.exObjValRespLaunchConfig))) })
	/**
	 * Retrieve all the launch config
	 * @return launch config found
	 */
	@GetMapping(value = { "/launch_config" }, produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> retrieveLaunchConfigs() {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("retrieveLaunchConfigs", null, null);

		ResponseEntity<Object> responseEntity;
		try {
			responseEntity = ResponseEntity.ok(launchPreferenceService.retrieveLaunchConfig());
			MDCUtil.endWSLogging(tStart, true, LOGGER, null, null);
		}
		catch (Exception e) {
			responseEntity = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
			MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
		}

		return responseEntity;
	}

	/**
	 * Check case where user/host not present in database
	 * @param user User
	 * @param host Host
	 * @return result of the check
	 */
	private boolean checkCaseUserHostNotPresentInDb(String user, String host) {
		return (user != null && targetService.retrieveTargetByNameAndType(user, TargetType.USER) == null
				&& host == null)
				|| (host != null && targetService.retrieveTargetByNameAndType(host, TargetType.HOST) == null
						&& user == null)
				|| (user != null && targetService.retrieveTargetByNameAndType(user, TargetType.USER) == null
						&& host != null && targetService.retrieveTargetByNameAndType(host, TargetType.HOST) == null);
	}

	@Operation(summary = "Create launches", description = SpringDocUtil.descriptionCreateLaunch,
			tags = "Launch Preference")
	@io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
			array = @ArraySchema(schema = @Schema(type = "array", implementation = LaunchEntity.class)),
			examples = @ExampleObject(value = SpringDocUtil.exObjValReqBodyCreateLaunch)))
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Creation has been done",
					content = @Content(
							array = @ArraySchema(schema = @Schema(type = "array", implementation = LaunchEntity.class)),
							examples = @ExampleObject(value = SpringDocUtil.exObjValRespCreateLaunch))),
			@ApiResponse(responseCode = "400", description = "Bad request",
					content = @Content(schema = @Schema(implementation = ErrorMessage.class))) })
	/**
	 * Create launches: take the json body of the request which corresponds to the list of
	 * launch entities
	 * <p>
	 * => LaunchConfig/LaunchPrefered/Target should already exists in order to create the
	 * launch, otherwise an error message will appear to warn the user to create the
	 * corresponding entity => Value can have value " " but not "" : database constraint
	 * not null on value column
	 * <p>
	 * Example: <pre>
	 * [
	 *     {
	 *         "config": {
	 *             "name":"name config 1"
	 *         },
	 *         "prefered": {
	 *             "name":"name prefered 1"
	 *         },
	 *         "target": {
	 *             "name":"name target 1"
	 *         },
	 *         "value":"value launch 1"
	 *     },
	 *     {
	 *         "config": {
	 *             "name":"name config 2"
	 *         },
	 *         "prefered": {
	 *             "name":"name prefered 2"
	 *         },
	 *         "target": {
	 *             "name":"name target 2"
	 *         },
	 *         "value":"value launch 2"
	 *     }
	 * ]
	 * </pre>
	 * @param launches Launches to create
	 * @return Created launches with theirs created ids
	 */
	@PostMapping(value = "/launch", consumes = { MediaType.APPLICATION_JSON_VALUE },
			produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> createLaunchPreference(@RequestBody List<LaunchEntity> launches) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("LaunchPreferenceController -> createLaunchPreference", null, null, launches.toString());

		// Check if there are errors in the inputs
		ResponseEntity<Object> response = launchPreferenceService.checkParametersLaunches(launches, tStart, "created");

		// If no error in the inputs
		if (response == null) {
			try {
				// save in database
				response = ResponseEntity.ok().body(launchPreferenceService.createLaunches(launches));
				MDCUtil.endWSLogging(tStart, true, LOGGER, null, null);
			}
			catch (Exception e) {
				response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
						new ErrorMessage("Creation of launches not done: Internal server error => " + e.getMessage()));
				MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
			}
		}
		return response;
	}

	@Operation(summary = "Create launch configs", description = SpringDocUtil.descriptionCreateLaunchConfig,
			tags = "Launch Preference")
	@io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
			array = @ArraySchema(schema = @Schema(type = "array", implementation = LaunchConfigEntity.class)),
			examples = @ExampleObject(value = SpringDocUtil.exObjValReqBodyCreateLaunchConfig)))
	@ApiResponses(
			value = {
					@ApiResponse(responseCode = "200", description = "Creation has been done",
							content = @Content(array = @ArraySchema(
									schema = @Schema(type = "array", implementation = LaunchConfigEntity.class)),
									examples = @ExampleObject(value = SpringDocUtil.exObjValRespLaunchConfig))),
					@ApiResponse(responseCode = "400", description = "Bad request",
							content = @Content(schema = @Schema(implementation = ErrorMessage.class))) })
	/**
	 * Create launch configs: take the json body of the request which corresponds to the
	 * list of launch config entities
	 * <p>
	 * Example: <pre>
	 * [
	 *     {
	 *         "name":"name of the config 1"
	 *     },
	 *     {
	 *         "name":"name of the config 2"
	 *     }
	 * ]
	 * </pre>
	 * @param configs Launch Configs to create with name: name of the config
	 * @return Created configs with theirs created ids
	 */
	@PostMapping(value = "/launch_config", consumes = { MediaType.APPLICATION_JSON_VALUE },
			produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> createLaunchConfig(@RequestBody List<LaunchConfigEntity> configs) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("LaunchPreferenceController -> createLaunchConfig", null, null, configs.toString());

		ResponseEntity<Object> response;
		if (configs.isEmpty() || configs.stream().anyMatch(c -> c.getName() == null)) {
			// case there is an error in the request body or empty list
			response = ResponseEntity.badRequest().body(new ErrorMessage("Configs not created: wrong parameters"));
		}
		else {
			try {
				// save in database
				response = ResponseEntity.ok().body(launchPreferenceService.createLaunchConfigs(configs));
				MDCUtil.endWSLogging(tStart, true, LOGGER, null, null);
			}
			catch (DataIntegrityViolationException e) {
				// case one of the config is already saved in database
				response = ResponseEntity.badRequest()
						.body(new ErrorMessage(
								"Configs not created: name of the config is empty or is already saved in database => "
										+ e.getMessage()));
				MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
			}
			catch (Exception e) {
				response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body(new ErrorMessage("Configs not created: Internal server error => " + e.getMessage()));
				MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
			}
		}
		return response;
	}

	@Operation(summary = "Create prefered", description = SpringDocUtil.descriptionCreateLaunchPrefered,
			tags = "Launch Preference")
	@io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
			array = @ArraySchema(schema = @Schema(type = "array", implementation = LaunchPreferredEntity.class)),
			examples = @ExampleObject(value = SpringDocUtil.exObjValReqBodyCreateLaunchPrefered)))
	@ApiResponses(
			value = {
					@ApiResponse(responseCode = "200", description = "Creation has been done",
							content = @Content(array = @ArraySchema(
									schema = @Schema(type = "array", implementation = LaunchPreferredEntity.class)),
									examples = @ExampleObject(value = SpringDocUtil.exObjValRespLaunchPrefered))),
					@ApiResponse(responseCode = "400", description = "Bad request",
							content = @Content(schema = @Schema(implementation = ErrorMessage.class))) })
	/**
	 * Create prefered: take the json body of the request which corresponds to the list of
	 * prefered entities
	 * <p>
	 * Example: <pre>
	 * [
	 *     {
	 *         "name":"name of the prefered 1",
	 *         "type":"ext-cfg"
	 *     },
	 *     {
	 *         "name":"name of the prefered 2",
	 *         "type":"pro"
	 *     }
	 * ]
	 * </pre>
	 * @param prefered Prefered to create with name: name of the prefered, type: code of
	 * the prefered (pro, arg, ext-cfg, launch, ver, svr, etc..)
	 * @return Created prefered with theirs created ids
	 */
	@PostMapping(value = "/launch_prefered", consumes = { MediaType.APPLICATION_JSON_VALUE },
			produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> createLaunchPrefered(@RequestBody List<LaunchPreferredEntity> prefered) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("LaunchPreferenceController -> createLaunchPrefered", null, null, prefered.toString());

		ResponseEntity<Object> response;
		if (prefered.isEmpty() || prefered.stream().anyMatch(p -> p.getName() == null || p.getType() == null)) {
			// case there is an error in the request body or empty list
			response = ResponseEntity.badRequest().body(new ErrorMessage("Prefered not created: wrong parameters"));
		}
		else {
			try {
				// save in database
				response = ResponseEntity.ok().body(launchPreferenceService.createLaunchPrefered(prefered));
				MDCUtil.endWSLogging(tStart, true, LOGGER, null, null);
			}
			catch (DataIntegrityViolationException e) {
				// case one of the prefered is already saved in database
				response = ResponseEntity.badRequest().body(new ErrorMessage(
						"Prefered not created: name of the prefered is empty or is already saved in database => "
								+ e.getMessage()));
				MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
			}
			catch (Exception e) {
				response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body(new ErrorMessage("Prefered not created: Internal server error => " + e.getMessage()));
				MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
			}
		}
		return response;
	}

	@Operation(summary = "Delete launches", description = SpringDocUtil.descriptionDeleteLaunch,
			tags = "Launch Preference")
	@io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
			array = @ArraySchema(schema = @Schema(type = "array", implementation = LaunchEntity.class)),
			examples = @ExampleObject(value = SpringDocUtil.exObjValReqBodyDeleteLaunch)))
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Delete has been done",
					content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
							examples = @ExampleObject(value = RESULT_DELETED))),
			@ApiResponse(responseCode = "400", description = "Bad request",
					content = @Content(schema = @Schema(implementation = ErrorMessage.class))) })
	/**
	 * Delete launches: take the json body of the request which corresponds to the list of
	 * launch entities
	 * <p>
	 * [ { "config": { "name":"name config 1" }, "prefered": { "name":"name prefered 1" },
	 * "target": { "name":"name target 1" } }, { "config": { "name":"name config 2" },
	 * "prefered": { "name":"name prefered 2" }, "target": { "name":"name target 2" } } ]
	 * </pre>
	 * @param launches Launches to delete
	 * @return RESULT_DELETED if ok or error otherwise
	 */
	@DeleteMapping(value = "/launch", consumes = { MediaType.APPLICATION_JSON_VALUE },
			produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> deleteLaunches(@RequestBody List<LaunchEntity> launches) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("LaunchPreferenceController -> deleteLaunches", null, null, launches.toString());

		// Check if there are errors in the inputs
		ResponseEntity<Object> response = launchPreferenceService.checkParametersDeleteLaunches(launches, tStart);

		// If no error in the inputs
		if (response == null) {
			try {
				// delete launches in database
				launchPreferenceService.deleteLaunches(launches);
				response = ResponseEntity.ok().body(RESULT_DELETED);
				MDCUtil.endWSLogging(tStart, true, LOGGER, null, null);
			}
			catch (Exception e) {
				response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body(new ErrorMessage("Delete launches not done: Internal server error => " + e.getMessage()));
				MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
			}
		}
		return response;
	}

	@Operation(summary = "Delete a launch config", description = SpringDocUtil.descriptionDeleteLaunchConfig,
			tags = "Launch Preference")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Delete has been done",
					content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
							examples = @ExampleObject(value = RESULT_DELETED))),
			@ApiResponse(responseCode = "400", description = "Bad request",
					content = @Content(schema = @Schema(implementation = ErrorMessage.class))) })
	/**
	 * Delete a launch config
	 * <p>
	 * - check name not empty - check selected launch config exist - check there is no
	 * launch associated to this launch config
	 * @param launchConfigName Launch Config name
	 * @return RESULT_DELETED if no error, error message otherwise
	 */
	@DeleteMapping(value = "/launch_config", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> deleteLaunchConfig(
			@RequestParam(value = PARAM_LAUNCH_CONFIG_NAME) String launchConfigName) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("LaunchPreferenceController -> deleteLaunchConfig", null, null, launchConfigName);

		// Check if there are errors in the inputs
		ResponseEntity<Object> response = launchPreferenceService.checkParameterDeleteLaunchConfig(launchConfigName,
				tStart);

		// If no error in the inputs
		if (response == null) {
			try {
				// delete launch config in database
				launchPreferenceService.deleteLaunchConfig(launchConfigName);
				response = ResponseEntity.ok().body(RESULT_DELETED);
				MDCUtil.endWSLogging(tStart, true, LOGGER, null, null);
			}
			catch (Exception e) {
				response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
						new ErrorMessage("Delete launch config not done: Internal server error => " + e.getMessage()));
				MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
			}
		}
		return response;
	}

	@Operation(summary = "Delete a launch prefered", description = SpringDocUtil.descriptionDeleteLaunchPrefered,
			tags = "Launch Preference")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Delete has been done",
					content = @Content(array = @ArraySchema(schema = @Schema(implementation = String.class)),
							examples = @ExampleObject(value = RESULT_DELETED))),
			@ApiResponse(responseCode = "400", description = "Bad request",
					content = @Content(schema = @Schema(implementation = ErrorMessage.class))) })
	/**
	 * Delete a launch prefered
	 * <p>
	 * - check name not empty - check selected launch prefered exist - check there is no
	 * launch associated to this launch prefered
	 * @param launchPreferedName Launch Prefered name
	 * @return RESULT_DELETED if no error, error message otherwise
	 */
	@DeleteMapping(value = "/launch_prefered", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<Object> deleteLaunchPrefered(
			@RequestParam(value = PARAM_LAUNCH_PREFERED_NAME) String launchPreferedName) {
		Instant tStart = Instant.now();
		MDCUtil.startWSLogging("LaunchPreferenceController -> deleteLaunchPrefered", null, null, launchPreferedName);

		// Check if there are errors in the inputs
		ResponseEntity<Object> response = launchPreferenceService.checkParameterDeleteLaunchPrefered(launchPreferedName,
				tStart);

		// If no error in the inputs
		if (response == null) {
			try {
				// delete launch prefered in database
				launchPreferenceService.deleteLaunchPrefered(launchPreferedName);
				response = ResponseEntity.ok().body(RESULT_DELETED);
				MDCUtil.endWSLogging(tStart, true, LOGGER, null, null);
			}
			catch (Exception e) {
				response = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorMessage(
						"Delete launch prefered not done: Internal server error => " + e.getMessage()));
				MDCUtil.endWSLogging(tStart, false, LOGGER, e.getMessage(), e);
			}
		}
		return response;
	}

}
