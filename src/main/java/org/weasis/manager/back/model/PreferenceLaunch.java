package org.weasis.manager.back.model;

public enum PreferenceLaunch {

	JNLP("jnlp"), VIEWER("viewer"), WEASIS("weasis");

	private String value;

	private PreferenceLaunch(String value) {
		this.value = value;
	}

	public static PreferenceLaunch createFromValue(String value) {
		for (PreferenceLaunch preferenceLaunch : values()) {
			if (preferenceLaunch.getValue().equals(value)) {
				return preferenceLaunch;
			}
		}
		return null;
	}

	public String getValue() {
		return value;
	}

	public String toString() {
		return value;
	}

}
