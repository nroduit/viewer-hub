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

package org.viewer.hub.front.views.weasis.preference.application.component;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * Entry (id + name) displayed in the Weasis profile/module grids. Id is null for an entry
 * not yet persisted.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NameEntry implements Serializable {

	@Serial
	private static final long serialVersionUID = 4021794306468377391L;

	private Long id;

	private String name;

	public boolean isNew() {
		return this.id == null;
	}

}
