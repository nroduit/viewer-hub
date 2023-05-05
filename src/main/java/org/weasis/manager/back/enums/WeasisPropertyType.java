package org.weasis.manager.back.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;

public enum WeasisPropertyType {

	// Weasis
	WEASIS_NAME("weasis.name", "Name of the Weasis application"),
	WEASIS_VERSION("weasis.version", "Application version. This property is mandatory, do not remove it."),
	WEASIS_PROFILE("weasis.profile", "Application profile"),
	WEASIS_AET("weasis.aet", "DICOM identity of the client (for DICOM send and DICOM print)"),
	WEASIS_RELEASE_NOTES("weasis.releasenotes", "Releases notes"), WEASIS_COPYRIGHTS("weasis.copyrights", "Copyrights"),
	WEASIS_UPDATE_RELEASE("weasis.update.release", "Show a message when a new release is available"),
	WEASIS_MAIN_UI("weasis.main.ui", "Application main user interface bundle. Mandatory with the default launcher."),
	WEASIS_RESOURCES_URL("weasis.resources.url",
			"Application resources (logo, presets, LUTs, dicom annotations configuration...)"),
	WEASIS_HELP_ONLINE("weasis.help.online", "Help online"),
	WEASIS_HELP_SHORTCUTS("weasis.help.shortcuts", "Help shortcuts"),
	WEASIS_LOOK_MAC_OSX("weasis.look.macosx",
			"Define the Look and Feel for the first launch related to the platform (macosx,linux,windows,...)"),
	WEASIS_LOOK("weasis.look",
			"Look and feel, if the Substance library is not loaded, Nimbus will be used by default."),
	WEASIS_CONTEXT_MENU_LUT_SHAPE("weasis.contextmenu.lutShape", "Context Menu of the selected view"),
	WEASIS_CONTEXT_MENU_LUT("weasis.contextmenu.lut", "Context Menu of the selected view"),
	WEASIS_CONTEXT_MENU_FILTER("weasis.contextmenu.filter", "Context Menu of the selected view"),
	WEASIS_MIN_NATIVE_VERSION("weasis.min.native.version",
			"Minimal required version of the native installer to connect to the remote Weasis repository (Weasis.war) "),
	WEASIS_CLEAN_PREVIOUS_VERSION("weasis.clean.previous.version",
			"If true, the plug-ins cache is cleared when the weasis current version is different from the previous launch"),
	WEASIS_PORTABLE_DICOM_DIRECTORY("weasis.portable.dicom.directory",
			"or loading DICOMs automatically in the portable Weasis distribution. Comma-separated directories relative to the Weasis executable file.\n"
					+ "# Ex. subdirectory : images/dicom,my images/dicom"),
	WEASIS_ALL_CINE_TOOLBAR_VISIBLE("weasis.all.cinetoolbar.visible",
			"Toolbars properties. They are by default visible. \n"
					+ "# Pattern of the property key: {bundle artifactId | weasis (all)}.{plugin container class name in lower case | all}.{toolbar class name in lower case}.property"),
	WEASIS_ALL_KEY_OBJECT_TOOLBAR_VISIBLE("weasis.all.keyobjecttoolbar.visible",
			"Toolbars properties. They are by default visible. \n"
					+ "# Pattern of the property key: {bundle artifactId | weasis (all)}.{plugin container class name in lower case | all}.{toolbar class name in lower case}.property"),

	WEASIS_DICOM_VIEWER_2D_ALL_ROTATION_TOOLBAR_VISIBLE("weasis-dicom-viewer2d.all.rotationtoolbar.visible",
			"Toolbars properties. They are by default visible. \n"
					+ "# Pattern of the property key: {bundle artifactId | weasis (all)}.{plugin container class name in lower case | all}.{toolbar class name in lower case}.property"),
	WEASIS_THEME_MACOSX("weasis.theme.macosx",
			"Define the Look and Feel for the first launch related to the platform (macosx,linux,windows,...)"),
	WEASIS_THEME("weasis.theme",
			"FlatLaf Look and feel, see https://www.formdev.com/flatlaf/themes/ and https://github.com/JFormDesigner/FlatLaf/tree/main/flatlaf-intellij-themes#themes."),
	WEASIS_SHOW_DISCLAIMER("weasis.show.disclaimer",
			"Show a disclaimer at the first launch of Weasis (requires to be accepted to start the application)"),
	WEASIS_TOOLBAR_MOUSE_LEFT("weasis.toolbar.mouse.left",
			"Default mouse button action, see list in org/weasis/core/api/gui/util/ActionW.java (the value is \"command\"): zoom,sequence,winLevel,rotation,measure,contextMenu,measure,crosshair,none"),
	WEASIS_TOOLBAR_MOUSE_MIDDLE("weasis.toolbar.mouse.middle",
			"Default mouse button action, see list in org/weasis/core/api/gui/util/ActionW.java (the value is \"command\"): zoom,sequence,winLevel,rotation,measure,contextMenu,measure,crosshair,none"),
	WEASIS_TOOLBAR_MOUSE_RIGHT("weasis.toolbar.mouse.right",
			"Default mouse button action, see list in org/weasis/core/api/gui/util/ActionW.java (the value is \"command\"): zoom,sequence,winLevel,rotation,measure,contextMenu,measure,crosshair,none"),
	WEASIS_TOOLBAR_MOUSE_WHEEL("weasis.toolbar.mouse.wheel",
			"Default mouse button action, see list in org/weasis/core/api/gui/util/ActionW.java (the value is \"command\"): zoom,sequence,winLevel,rotation,measure,contextMenu,measure,crosshair,none"),
	WEASIS_TOOLBAR_LAYOUT_BUTTON("weasis.toolbar.layout.button", "Layout button to choose the number of views"),
	WEASIS_TOOLBAR_SYNCH_BUTTON("weasis.toolbar.synch.button",
			"Synch button to synchronize series when there are multiple views"),
	WEASIS_ACQUIRE_META_GLOBAL_DISPLAY("weasis.acquire.meta.global.display",
			"Global: tags at the patient or study level"),
	WEASIS_ACQUIRE_META_GLOBAL_EDIT("weasis.acquire.meta.global.edit", "Global: tags at the patient or study level"),
	WEASIS_ACQUIRE_META_GLOBAL_REQUIRED("weasis.acquire.meta.global.required",
			"Global: tags at the patient or study level"),
	WEASIS_ACQUIRE_META_SERIES_DISPLAY("weasis.acquire.meta.series.display", "Series: tags at the series level"),
	WEASIS_ACQUIRE_META_SERIES_EDIT("weasis.acquire.meta.series.edit", "Series: tags at the series level"),
	WEASIS_ACQUIRE_META_SERIES_REQUIRED("weasis.acquire.meta.series.required", "Series: tags at the series level"),
	WEASIS_ACQUIRE_META_IMAGE_DISPLAY("weasis.acquire.meta.image.display", "Image: tags at the image level"),
	WEASIS_ACQUIRE_META_IMAGE_EDIT("weasis.acquire.meta.image.edit", "Image: tags at the image level"),
	WEASIS_ACQUIRE_META_IMAGE_REQUIRED("weasis.acquire.meta.image.required", "Image: tags at the image level"),
	WEASIS_BASE_VIEWER_2D_ALL_ROTATION_TOOLBAR_ENABLE("weasis-base-viewer2d.all.rotationtoolbar.enable",
			"enable:  create or not the component (cannot be displayed through the menu Display, if false the visible property has no effect)"),
	WEASIS_BASE_VIEWER_2D_ALL_IMPORT_TOOLBAR_ENABLE("weasis-base-viewer2d.all.importtoolbar.enable",
			"enable:  create or not the component (cannot be displayed through the menu Display, if false the visible property has no effect)"),
	WEASIS_BASE_VIEWER_2D_ALL_MINI_TOOL_ENABLE("weasis-base-viewer2d.all.minitool.enable",
			"enable:  create or not the component (cannot be displayed through the menu Display, if false the visible property has no effect)"),
	WEASIS_BASE_VIEWER_2D_ALL_IMAGE_TOOL_ENABLE("weasis-base-viewer2d.all.imagetool.enable",
			"enable:  create or not the component (cannot be displayed through the menu Display, if false the visible property has no effect)"),
	WEASIS_BASE_VIEWER_2D_ALL_MEASURE_TOOL_ENABLE("weasis-base-viewer2d.all.measuretool.enable",
			"enable:  create or not the component (cannot be displayed through the menu Display, if false the visible property has no effect)"),

	// Org
	ORG_OSGI_FRAMEWORK_SYSTEM_PACKAGE_EXTRA("org.osgi.framework.system.packages.extra", ""),
	ORG_OSGI_FRAMEWORK_STORAGE("org.osgi.framework.storage",
			"The following property explicitly specifies the location of the bundle\n"
					+ "cache, which defaults to \"felix-cache\" in the current working directory.\n"
					+ "If this value is not absolute, then the felix.cache.rootdir controls\n"
					+ "how the absolute location is calculated. (See next property)"),
	ORG_OSGI_FRAMEWORK_STORAGE_CLEAN("org.osgi.framework.storage.clean",
			"The following property controls whether the bundle cache is flushed\n"
					+ "the first time the framework is initialized. Possible values are \"none\" and \"onFirstInit\"; the default is \"none\"."),
	ORG_OSGI_FRAMEWORK_START_LEVEL_BEGINNING("org.osgi.framework.startlevel.beginning",
			"Sets the initial start level of the framework upon startup."),
	ORG_APACHE_SLING_COMMONS_LOG_LEVEL("org.apache.sling.commons.log.level",
			"This may be any of the defined logging levels TRACE, DEBUG, INFO, WARN, ERROR."),
	ORG_WEASIS_BASE_EXPLORER_DEFAULT_EXPLORER_FACTORY("org.weasis.base.explorer.DefaultExplorerFactory	", ""),
	ORG_WEASIS_DICOM_EXPLORER_MIME_SYSTEM_APP_FACTORY("org.weasis.dicom.explorer.MimeSystemAppFactory", ""),
	ORG_WEASIS_DICOM_EXPLORER_DICOM_EXPLORER_FACTORY("org.weasis.dicom.explorer.DicomExplorerFactory", ""),
	ORG_WEASIS_DICOM_EXPLORER_PREF_WADO_PREF_FACTORY("org.weasis.dicom.explorer.pref.WadoPrefFactory", ""),
	ORG_WEASIS_DICOM_EXPLORER_PREF_DOWNLOAD_SERIES_DOWNLOAD_PREF_FACTORY(
			"org.weasis.dicom.explorer.pref.download.SeriesDownloadPrefFactory", ""),
	ORG_WEASIS_DICOM_EXPLORER_PREF_NODE_DICOM_NODE_PREF_FACTORY(
			"org.weasis.dicom.explorer.pref.node.DicomNodePrefFactory", ""),

	// Felix,
	FELIX_START_LEVEL_BUNDLE("felix.startlevel.bundle", "Sets the start level of newly installed bundles."),
	FELIX_NATIVE_PROCESSOR_ALIAS_ARM_LE("felix.native.processor.alias.arm_le", "Processor alias for native libraries"),
	FELIX_LOG_LEVEL("felix.log.level",
			"Set the logging levels for OSGI framework  0=None / 1(default)=Error / 2=Warning / 3=Information / 4=Debug"),
	FELIX_CACHE_ROOT_DIR("felix.cache.rootdir",
			"The following property is used to convert a relative bundle cache\n location into an absolute one by specifying the root to prepend to\n the relative cache path. The default for this property is the\n"
					+ "current working directory."),
	FELIX_AUTO_START_1("felix.auto.start.1", ""), FELIX_AUTO_START_2("felix.auto.start.2", ""),
	FELIX_AUTO_START_3("felix.auto.start.3", ""), FELIX_AUTO_START_5("felix.auto.start.5", ""),
	FELIX_AUTO_START_7("felix.auto.start.7", ""), FELIX_AUTO_START_10("felix.auto.start.10", ""),
	FELIX_AUTO_START_12("felix.auto.start.12", ""), FELIX_AUTO_START_15("felix.auto.start.15", ""),
	FELIX_AUTO_START_30("felix.auto.start.30", ""), FELIX_AUTO_START_35("felix.auto.start.35", ""),
	FELIX_AUTO_START_40("felix.auto.start.40", ""), FELIX_AUTO_START_60("felix.auto.start.60", ""),
	FELIX_AUTO_START_45("felix.auto.start.45", ""), FELIX_AUTO_START_70("felix.auto.start.70", ""),
	FELIX_AUTO_START_75("felix.auto.start.75", ""), FELIX_AUTO_START_85("felix.auto.start.85", ""),
	FELIX_AUTO_START_100("felix.auto.start.100", ""), FELIX_AUTO_INSTALL_86("felix.auto.install.86", ""),
	FELIX_AUTO_START_110("felix.auto.start.110", ""), FELIX_AUTO_INSTALL_23("felix.auto.install.23", ""),
	FELIX_AUTO_START_115("felix.auto.start.115", ""), FELIX_AUTO_START_120("felix.auto.start.120", ""),
	FELIX_AUTO_INSTALL_121("felix.auto.install.120", ""),

	// Framework,
	FRAMEWORK_SYSTEM_PACKAGES_EXTRA_BASIC("framework.system.packages.extra.basic",
			"To append packages to the default set of exported system packages, set this value."),

	// JPEG,
	JPEG_LOSSY_RGB_MANUFACTURER_LIST("jpeg.lossy.rgb.manufacturer.list",
			"List of manufacturer DICOM values which using an RGB model for JPEG lossy");

	/*
	 * Code of the enum
	 */
	private final String code;

	/**
	 * Description of the enum
	 */
	private final String description;

	/**
	 * Constructor
	 * @param code Code of the enum
	 * @param description Description of the enum
	 */
	WeasisPropertyType(final String code, final String description) {
		this.code = code;
		this.description = description;
	}

	/**
	 * Get the enum from the code in parameter
	 * @param code Code of the enum
	 * @return weasisPropertyType found
	 */
	@JsonCreator
	public static WeasisPropertyType fromCode(final String code) {
		if (code != null) {
			return Arrays.stream(WeasisPropertyType.values())
				.filter(weasisPropertyType -> code.trim().equalsIgnoreCase(weasisPropertyType.getCode()))
				.findFirst()
				.orElse(null);
		}
		return null;
	}

	/**
	 * Get the enum from the description in parameter
	 * @param description Description of the enum
	 * @return weasisPropertyType found
	 */
	public static WeasisPropertyType fromDescription(final String description) {
		if (description != null) {
			return Arrays.stream(WeasisPropertyType.values())
				.filter(weasisPropertyType -> description.trim().equalsIgnoreCase(weasisPropertyType.getDescription()))
				.findFirst()
				.orElse(null);
		}
		return null;
	}

	/**
	 * Getter for code
	 * @return Code of the enum
	 */
	@JsonValue
	public String getCode() {
		return code;
	}

	/**
	 * Getter for description
	 * @return Description of the enum
	 */
	public String getDescription() {
		return description;
	}

	@Override
	public String toString() {
		return description;
	}

}
