package org.weasis.manager.back.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VersionUtil {

	public static final String RETRIEVE_VERSION_QUALIFIER_REGEX = "(\\d+(\\.\\d+)++)(?=\\D|$)";

	public static String retrieveVersionWithoutQualifier(String versionToEvaluate) {
		Pattern pattern = Pattern.compile(RETRIEVE_VERSION_QUALIFIER_REGEX);
		Matcher matcher = pattern.matcher(versionToEvaluate);
		if (matcher.find()) {
			return matcher.group(1);
		}
		return null;
	}

	public static String retrieveQualifierWithoutVersion(String versionToEvaluate) {
		Pattern pattern = Pattern.compile(RETRIEVE_VERSION_QUALIFIER_REGEX);
		Matcher matcher = pattern.matcher(versionToEvaluate);
		if (matcher.find()) {
			return versionToEvaluate.substring(matcher.end());
		}
		return null;
	}

}
