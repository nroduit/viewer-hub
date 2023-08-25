package org.weasis.manager.back.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum WeasisPropertyCategory {

	OSGI("Osgi"), FELIX("Felix"), WEASIS("Weasis"), ORG("Org"), FRAMEWORK("Framework"), JPEG("Jpeg"),
	DOWNLOAD("Download"), FELIX_CONFIG("Felix Config"), FELIX_INSTALL("Felix Install"), LOG("Log"), LOCK("Lock"),
	LAUNCH("Launch"), DOC("Doc"), GENERAL("General"), DICOM("Dicom"), VIEWER("Viewer"), UI("Ui"), METADATA("Metadata"),
	FACTORY("Factory");

	/**
	 * Label of the enum
	 */
	private final String label;

	/**
	 * Constructor
	 * @param label Label
	 */
	WeasisPropertyCategory(String label) {
		this.label = label;
	}

	public static WeasisPropertyCategory fromLabel(final String label) {
		if (label != null) {
			return Arrays.stream(WeasisPropertyCategory.values())
				.filter(weasisPropertyCategory -> label.trim().equalsIgnoreCase(weasisPropertyCategory.getLabel()))
				.findFirst()
				.orElse(null);
		}
		return null;
	}

}
