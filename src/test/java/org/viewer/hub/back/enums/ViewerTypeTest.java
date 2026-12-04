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

package org.viewer.hub.back.enums;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ViewerTypeTest {

	@Test
	void supports_weasis_ohif_and_slicer() {
		assertArrayEquals(new ViewerType[] { ViewerType.WEASIS, ViewerType.OHIF, ViewerType.SLICER },
				ViewerType.values());
	}

	@Test
	void rejects_microdicom_which_is_no_longer_supported() {
		// valueOf is what the database converter and the request parameter binding use
		assertThrows(IllegalArgumentException.class, () -> ViewerType.valueOf("MICRODICOM"));
	}

}
