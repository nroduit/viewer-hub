package org.weasis.manager.back.constant;

public final class CommandName {

	public static final String WEASIS_CONFIG_COMMAND = "$weasis:config wcfg=";

	public static final String WEASIS_DICOM_GET_COMMAND = "$dicom:get -w";

	// Protocol for launching weasis
	public static final String LAUNCH_URL_WEASIS_COMMANDS_CONFIG2 = "weasis://%s %s";

	public static final String LAUNCH_URL_WEASIS_COMMANDS_CONFIG = "weasis://%s";

	private CommandName() {
		// Private constructor to hide implicit one
	}

}
