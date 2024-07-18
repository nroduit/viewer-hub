/*
 *
 *  * Copyright (c) 2022-2024 Weasis Team and other contributors.
 *  *
 *  * This program and the accompanying materials are made available under the terms of the Eclipse
 *  * Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  * License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *  *
 *  * SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.weasis.manager.back.model;

public class LaunchPreference {

	public static String LAUNCH_PREFERENCE_NAME_LAUNCH = "launch";

	public static String LAUNCH_PREFERENCE_NAME_EXT_CONFIG = "ext-config";

	public static String LAUNCH_PREFERENCE_NAME_VERSION = "version";

	private Long id; // Module ID

	private String name; // Module Name

	private String value; // Preference Content

	public LaunchPreference(Long id, String name, String value) {
		this.id = id;
		this.name = name;
		this.value = value;
	}

	public LaunchPreference(String name, String value) {
		this.name = name;
		this.value = value;
	}

	public Long getId() {
		return this.id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}

}
