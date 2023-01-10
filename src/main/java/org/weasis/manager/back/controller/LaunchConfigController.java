package org.weasis.manager.back.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.constant.MDCConstants;
import org.weasis.manager.back.controller.exception.WeasisException;
import org.weasis.manager.back.enums.PreferredType;
import org.weasis.manager.back.enums.WeasisLevelMessageType;
import org.weasis.manager.back.model.PerformanceModel;
import org.weasis.manager.back.model.weasis.WeasisMessage;
import org.weasis.manager.back.service.LaunchPreferenceService;
import org.weasis.manager.back.service.PackageService;
import org.weasis.manager.back.util.InetUtil;
import org.weasis.manager.back.util.JsonUtil;
import org.weasis.manager.back.util.MDCUtil;
import org.weasis.manager.back.util.MultiValueMapUtil;
import org.weasis.manager.back.util.PackageUtil;
import org.weasis.manager.back.util.PropertiesLoader;
import org.weasis.manager.back.util.StringUtil;

/**
 * Resource class for Weasis Launch configuration manifest
 */
@Controller
@RequestMapping(EndPoint.LAUNCH_CONFIG_PATH)
@Tag(name = "Weasis Config Preference", description = "API Endpoints for Weasis Config Preference")
@Validated
@Slf4j
public class LaunchConfigController {

	public static final String PARAM_USER = "user";

	public static final String PARAM_HOST = "host";

	public static final String PARAM_LAUNCH_EXT_CONFIG = "ext-cfg";

	public static final String PARAM_LAUNCH_VERSION = "ver";

	static final String HOST_PARAM_BYPASS_VALUE = "unknown";

	static final String DEFAULT_PROFILE = "default";

	//////////////////////////////////////////////////////////////////////////////

	private static final UnaryOperator<String> hostWithoutPrefix = s -> s.replaceFirst("^(?i)host_", "");

	private static final Function<String, Optional<String>> optionalValidParam = str -> Optional.ofNullable(str)
			.map(String::trim).filter(s -> !(s.isEmpty())).map(String::toLowerCase);

	//////////////////////////////////////////////////////////////////////////////

	// Mapping generic parameter
	private static final String MDC_WEASIS_USER_ID = MDCConstants.MDC_PARAM1;

	private static final String MDC_WEASIS_HOST = MDCConstants.MDC_PARAM2;

	private static final String MDC_WEASIS_TYPE = MDCConstants.MDC_PARAM3;

	private static final String MDC_WEASIS_SERIE_UID = MDCConstants.MDC_PARAM4;

	private static final String MDC_WEASIS_MODALITY = MDCConstants.MDC_PARAM5;

	private static final String MDC_WEASIS_IMAGE_NUMBER = MDCConstants.MDC_PARAM6;

	private static final String MDC_WEASIS_SIZE = MDCConstants.MDC_PARAM7;

	private static final String MDC_WEASIS_TIME = MDCConstants.MDC_PARAM8;

	private static final String MDC_WEASIS_RATE = MDCConstants.MDC_PARAM9;

	private static final String MDC_WEASIS_ERRORS = MDCConstants.MDC_PARAM10;

	// Services
	private final LaunchPreferenceService launchPreferenceService;

	private final PackageService packageService;

	/**
	 * Autowired constructor
	 * @param launchPreferenceService Launch Preference Service
	 */
	@Autowired
	public LaunchConfigController(final LaunchPreferenceService launchPreferenceService,
			final PackageService packageService) {
		this.launchPreferenceService = launchPreferenceService;
		this.packageService = packageService;
	}

	@Operation(summary = "Retrieve launch preferences for the user/host in parameter and generate a config xml",
			description = "Retrieve launch preferences for the user/host in parameter and generate a config xml",
			tags = "Weasis Config Preference")
	/**
	 * Retrieve launch preferences for the user/host in parameter and generate a config
	 * file
	 * @param requestParams Request params
	 * @param request Http request
	 * @param model Model for freemarker
	 * @return the generated launch preference config
	 */
	@GetMapping(produces = { MediaType.APPLICATION_XML_VALUE })
	public String retrieveLaunchConfigPreferences(@RequestParam MultiValueMap<String, String> requestParams,
			// ServerHttpRequest request, Model model) {
			HttpServletRequest request, Model model) {
		log.debug("retrieveLaunchConfigPreferences");

		// HANDLE launchConfig.properties PARAMETERS
		MultiValueMap<String, String> launchPropertiesMap = PropertiesLoader.getNewLaunchPropertyMap();

		// HANDLE QUERY REQUEST PARAMETERS
		requestParams.forEach((key, valueList) -> {
			valueList.forEach(value -> {
				MultiValueMapUtil.multiValueMapAddFirst(launchPropertiesMap, key.trim(),
						removeEnglobingQuotes(Objects.toString(value, "").trim()));
			});
		});
		// TODO handle properties valueList to handle only one property key in the
		// launchPropertiesMap
		// >> get inspired from WeasisConfig.handleRequestPropertyParameter(..)

		// --------------------------------------------------------------------------------------------------------------
		// OVERLOADS PREFERENCES FOR USER/HOST

		final String userParam = launchPropertiesMap.getFirst(PARAM_USER);
		final String hostParam = launchPropertiesMap.getFirst(PARAM_HOST);
		final String extendedConfigParam = launchPropertiesMap.getFirst(PARAM_LAUNCH_EXT_CONFIG);

		// GET_USER from parameters
		String user = optionalValidParam.apply(userParam).orElse(null);

		// GET_HOST from IP/DNS (X-FORWARDED FOR attributes)
		String host = InetUtil.getClientHost(request, optionalValidParam.apply(hostParam).map(hostWithoutPrefix),
				HOST_PARAM_BYPASS_VALUE);

		// GET_CONFIG from parameter (if not given DEFAULT is used)
		String extendedConfig = optionalValidParam.apply(extendedConfigParam).orElse(DEFAULT_PROFILE);

		MultiValueMap<String, String> launchPropertiesFilledWithDBValues = new LinkedMultiValueMap<>();

		// Build Launch Configuration
		launchPropertiesFilledWithDBValues = launchPreferenceService.buildLaunchConfiguration(launchPropertiesMap, user,
				host, extendedConfig);

		// Determine weasis package version to use
		determineWeasisPackageVersion(request.getHeader("User-Agent"), launchPropertiesFilledWithDBValues);

		// Map to the freemarker model
		launchPreferenceService.freeMarkerModelMapping(model, launchPropertiesFilledWithDBValues);

		MultiValueMap<String, String> finalLaunchPropertiesFilledWithDBValues = launchPropertiesFilledWithDBValues;
		log.info("[LAUNCH CONFIG PREFERENCES]\n" + launchPropertiesFilledWithDBValues.keySet().stream()
				.map(k -> k + "=" + finalLaunchPropertiesFilledWithDBValues.get(k)).collect(Collectors.joining(",\n")));

		return "launchConfigTemplate";
	}

	/**
	 * Determine version to use
	 * @param userAgent User Agent
	 * @param launchPropertiesMap Launch Properties associated to the user/host
	 */
	private void determineWeasisPackageVersion(String userAgent, MultiValueMap<String, String> launchPropertiesMap) {
		String version = null;

		// Retrieve version xx.xx.xx
		if (userAgent != null && userAgent.contains(StringUtil.LEFT_PARENTHESIS)) {
			String weasisVersion = userAgent.substring(0, userAgent.indexOf(StringUtil.LEFT_PARENTHESIS));
			if (weasisVersion.contains(StringUtil.SLASH)) {
				version = weasisVersion.substring(weasisVersion.indexOf(StringUtil.SLASH) + 1).trim();
			}
		}

		// Retrieve qualifier if defined in launch configuration
		String qualifier = launchPropertiesMap.get(PreferredType.QUALIFIER.getCode()) != null
				? launchPropertiesMap.get(PreferredType.QUALIFIER.getCode()).stream().findFirst().orElse(null) : null;

		// Set packageVersion in freemarker model otherwise throw an exception
		String packageVersionToUse = packageService.retrieveAvailablePackageVersionToUse(version, qualifier);
		if (packageVersionToUse != null) {
			// Set in the variables of freemarker
			launchPropertiesMap.add(PackageUtil.FREEMARKER_PACKAGE_VERSION, packageVersionToUse);
		}
		else {
			throw new WeasisException(JsonUtil.serialize(new WeasisMessage("Package version",
					"Version not installed on server", WeasisLevelMessageType.WARN)));
		}
	}

	private static String removeEnglobingQuotes(String value) {
		return value.replaceAll("(^\")|(\"$)", "");
	}

	/**
	 * Log performances of weasis in Kibana
	 * @param performanceModel Performance model
	 */
	@PostMapping(value = "/perf", consumes = { MediaType.APPLICATION_JSON_VALUE })
	@ResponseBody
	public void logWeasisPerf(@RequestBody @Valid PerformanceModel performanceModel) {
		Instant tStart = Instant.now();
		try {
			MDCUtil.startWSLogging("logWeasisPerf", null, "Weasis");
			MDC.put(MDC_WEASIS_USER_ID, performanceModel.getUserId());
			MDC.put(MDC_WEASIS_HOST, performanceModel.getHost());
			MDC.put(MDC_WEASIS_TYPE, performanceModel.getType());
			MDC.put(MDC_WEASIS_SERIE_UID, performanceModel.getSeriesUID());
			MDC.put(MDC_WEASIS_MODALITY, performanceModel.getModality());
			MDC.put(MDC_WEASIS_IMAGE_NUMBER, Integer.toString(performanceModel.getNbImages()));
			MDC.put(MDC_WEASIS_SIZE, Long.toString(performanceModel.getSize()));
			MDC.put(MDC_WEASIS_TIME, Long.toString(performanceModel.getTime()));
			MDC.put(MDC_WEASIS_RATE, performanceModel.getRate());
			MDC.put(MDC_WEASIS_ERRORS, Integer.toString(performanceModel.getErrors()));
		}
		finally {
			MDCUtil.endWSLogging(tStart, true, null, null);
		}
	}

}
