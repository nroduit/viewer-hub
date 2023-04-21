/*
 * Copyright (c) 2022 Karnak Team and other contributors.
 *
 * This program and the accompanying materials are made available under the terms of the Eclipse
 * Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 * License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 */
package org.weasis.manager.front.views.override.component;

import org.apache.commons.lang3.StringUtils;

/**
 * Filter for Override config
 */
public class OverrideConfigFilter {

	private String packageVersion;

	private String launchConfig;

	private String group;

	public OverrideConfigFilter() {
		this.packageVersion = "";
		this.launchConfig = "";
		this.group = "";

	}

	public String getPackageVersion() {
		return packageVersion;
	}

	public void setPackageVersion(String packageVersion) {
		this.packageVersion = packageVersion;
	}

	public String getLaunchConfig() {
		return launchConfig;
	}

	public void setLaunchConfig(String launchConfig) {
		this.launchConfig = launchConfig;
	}

	public String getGroup() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}

	public boolean hasFilter() {
		return StringUtils.isNotBlank(packageVersion) || StringUtils.isNotBlank(launchConfig)
				|| StringUtils.isNotBlank(group);
	}

}
