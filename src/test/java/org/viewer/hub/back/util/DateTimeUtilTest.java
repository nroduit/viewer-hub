/*
 *  Copyright (c) 2022-2025 Weasis Team and other contributors.
 *
 *  This program and the accompanying materials are made available under the terms of the Eclipse
 *  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 *  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.viewer.hub.back.util;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.TimeZone;

import org.junit.jupiter.api.Test;

class DateTimeUtilTest {

	@Test
	void givenTimeZoneChangedInBetween_whenRetrieveDuration_thenElapsedTime() {
		TimeZone initial = TimeZone.getDefault();
		try {
			TimeZone.setDefault(TimeZone.getTimeZone("GMT+1"));
			Instant start = Instant.now().minusSeconds(5);
			// The clock of the server moves by one hour, as with daylight saving time
			TimeZone.setDefault(TimeZone.getTimeZone("GMT+2"));

			long duration = DateTimeUtil.retrieveDurationFromInstantInMs(start);

			assertTrue(duration >= 5_000 && duration < Duration.ofMinutes(1).toMillis(), "duration: " + duration);
		}
		finally {
			TimeZone.setDefault(initial);
		}
	}

}
