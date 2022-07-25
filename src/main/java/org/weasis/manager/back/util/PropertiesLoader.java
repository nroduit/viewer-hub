package org.weasis.manager.back.util;

import java.io.InputStream;
import java.time.Instant;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

public class PropertiesLoader {

	private static final Logger LOGGER = LoggerFactory.getLogger(PropertiesLoader.class);

	private static final String APP_PROPERTIES_FILENAME = "weasisconfig.properties";

	private static final String LAUNCH_PROPERTIES_FILENAME = "launchConfig.properties";

	private static final Properties globalProperties = new Properties();

	private static final Properties launchProperties = new Properties();

	private static LinkedMultiValueMap<String, String> launchPropertyMap = null;

	public static boolean loadProperties() {
		Instant tStart = Instant.now();

		MDCUtil.startPropertiesLoadingLogging();

		try {
			// for (String resourceName : new String[] { APP_PROPERTIES_FILENAME,
			// LAUNCH_PROPERTIES_FILENAME })
			// try (InputStream is =
			// PropertiesLoader.class.getClassLoader().getResourceAsStream(resourceName))
			// {
			// globalProperties.load(is);
			// }
			// try (InputStream is = PropertiesLoader.class.getClassLoader()
			// .getResourceAsStream(APP_PROPERTIES_FILENAME)) {
			// globalProperties.load(is);
			// }
			try (InputStream is = PropertiesLoader.class.getClassLoader()
					.getResourceAsStream(LAUNCH_PROPERTIES_FILENAME)) {
				launchProperties.load(is);

				launchPropertyMap = new LinkedMultiValueMap<>();

				launchProperties.forEach((key, value) -> {
					String[] splitProp = ((String) key).split("^property_");
					if (splitProp.length == 2) {
						key = "pro";
						value = String.format("%s %s", splitProp[1], value);
					}
					launchPropertyMap.add((String) key, (String) value);
				});
			}
		}
		catch (Exception e) {
			MDCUtil.endPropertiesLoadingLogging(tStart, false, LOGGER, e);
			return false;
		}

		MDCUtil.endPropertiesLoadingLogging(tStart, true, LOGGER, null);
		return true;
	}

	// public static Properties getGlobalProperties() {
	// return globalProperties;
	// }

	public static Properties getLaunchProperties() {
		return launchProperties;
	}

	public static MultiValueMap<String, String> getNewLaunchPropertyMap() {
		if (launchPropertyMap == null) {
			loadProperties();
		}
		// Deep copy in order to not interfere with initial property map
		return launchPropertyMap.deepCopy();
	}

}
