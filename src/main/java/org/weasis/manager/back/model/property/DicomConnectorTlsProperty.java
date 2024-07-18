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

package org.weasis.manager.back.model.property;

public class DicomConnectorTlsProperty {

	private boolean mode;

	private boolean needClientAuthentication;

	public boolean getMode() {
		return this.mode;
	}

	public void setMode(boolean mode) {
		this.mode = mode;
	}

	public boolean isNeedClientAuthentication() {
		return this.needClientAuthentication;
	}

	public void setNeedClientAuthentication(boolean needClientAuthentication) {
		this.needClientAuthentication = needClientAuthentication;
	}

}
