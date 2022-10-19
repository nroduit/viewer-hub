package org.weasis.manager.back.constant;

/**
 * Paths for endpoints
 */
public class EndPoint {

	// Paths
	private static final String PREFIX_PATH = "/weasisconfig/ws";

	// Group
	public static final String GROUP_PATH = PREFIX_PATH + "/group";

	// LaunchConfig
	public static final String LAUNCH_CONFIG_PATH = PREFIX_PATH + "/launchConfig";

	// LaunchPreference and Preference
	public static final String PREFERENCES_PATH = PREFIX_PATH + "/preferences";

	// Module
	public static final String MODULES_PATH = PREFIX_PATH + "/weasismodules";

	// Target
	public static final String TARGET_PATH = PREFIX_PATH + "/target";

	// Statistics
	public static final String STATISTIC_PATH = PREFIX_PATH + "/statistic";

	// Spring doc
	public static final String SPRING_DOC_PATH = "/swagger-ui/index.html?url=/weasisconfig/v3/api-docs";

	// Manifest
	public static final String MANIFEST_PATH = "/manifest";

	// TODO: to set path in RequestManifest when deploy
	// public static final String MANIFEST_PATH = "/RequestManifest";

	// Display
	public static final String DISPLAY_PATH = "/display";

}
