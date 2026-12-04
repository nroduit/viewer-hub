/*
 *  Copyright (c) 2022-2026 Weasis Team and other contributors.
 *
 *  This program and the accompanying materials are made available under the terms of the Eclipse
 *  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 *  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.viewer.hub.back.util;

public class PackageUtil {

	public static final String NO_QUALIFIER = "-NO_QUALIFIER";

	public static final String FREEMARKER_PACKAGE_VERSION = "packageVersion";

	public static final String FREEMARKER_PROPERTIES_PACKAGE_VERSION_ID = "packageVersionId";

	public static final String PROPERTIES_PACKAGE_VERSION_NAME = "packageVersionName";

	public static final String FREEMARKER_PROPERTIES_LAUNCH_CONFIG_ID = "launchConfigId";

	public static final String PROPERTIES_LAUNCH_CONFIG_NAME = "launchConfigName";

	public static final String FREEMARKER_PROPERTIES_GROUP_ID = "groupId";

	public static final String PROPERTIES_GROUP_NAME = "groupName";

	public static final String FREEMARKER_PACKAGE_CONFIG_ID = "packageConfigId";

	public static final String FREEMARKER_CONFIG_CACHE_KEY = "configCacheKey";

	public static final String FREEMARKER_PROPERTIES_I18N_VERSION = "i18nVersion";

	/**
	 * Set when the Weasis 5 package carries its translation packages (bundle-i18n): the
	 * client then reads them from the codebase of the package, the very packages its signed
	 * integrity list names
	 */
	public static final String FREEMARKER_I18N_BUNDLED = "i18nBundled";

	/** The folder of the translation packages in a native package */
	public static final String BUNDLE_I18N_FOLDER = "bundle-i18n";

	public static final String CURRENT_BUILD_POINTER_FILE = "current";

	/**
	 * Name of the launch property giving the configuration of the package: Weasis 5
	 * reads weasis.config.properties, the 4.x clients felix.config.properties (the
	 * default of the template).
	 */
	public static final String FREEMARKER_CONFIG_PROPERTY_NAME = "configPropertyName";

	public static final String WEASIS_5_CONFIG_PROPERTY = "weasis.config.properties";

	/** Set in the freemarker model when no package can be served to the client. */
	public static final String FREEMARKER_PACKAGE_REFUSED = "packageRefused";

	/** Launch property carrying the reason why no package is served to the client. */
	public static final String WEASIS_PACKAGE_REFUSED_PROPERTY = "weasis.package.refused";

}
