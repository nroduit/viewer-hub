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

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * Helper for date time formats
 */
public class DateTimeUtil {

	private DateTimeUtil() {
		// Private constructor to hide implicit one
	}

	/**
	 * Date -> LocalDate
	 * @param dateToTransform Date to transform
	 * @return LocalDate
	 */
	public static LocalDate toLocalDate(Date dateToTransform) {
		return dateToTransform != null ? dateToTransform.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
				: null;
	}

	/**
	 * Date -> LocalTime
	 * @param dateToTransform Date to transform
	 * @return LocalTime
	 */
	public static LocalTime toLocalTime(Date dateToTransform) {
		return dateToTransform != null
				? LocalDateTime.ofInstant(dateToTransform.toInstant(), ZoneId.systemDefault()).toLocalTime() : null;
	}

	/**
	 * LocalDate + LocalTime -> LocalDateTime
	 * @param localDate LocalDate to transform
	 * @param localTime LocalTime to transform
	 * @return LocalDateTime
	 */
	public static LocalDateTime toLocalDateTime(LocalDate localDate, LocalTime localTime) {
		return localDate != null && localTime != null ? localTime.atDate(localDate)
				: localDate != null ? localDate.atStartOfDay() : null;
	}

	/**
	 * Calculate the time between the instant in parameter and now. An instant does not
	 * depend on the time zone: the duration stays right when the clocks change.
	 * @param start Start of the duration
	 * @return time calculated in milliseconds
	 */
	public static long retrieveDurationFromInstantInMs(Instant start) {
		return ChronoUnit.MILLIS.between(start, Instant.now());
	}

	/**
	 * Parse Iso 8601 date String and format to the requested formatter
	 * @param iso8601Date Date to format
	 * @return
	 */
	public static String parseIso8601DateStringToReadableFormat(String iso8601Date, DateTimeFormatter outputFormatter) {
		String toReturn = null;

		if (iso8601Date != null && outputFormatter != null) {
			// Parse the input date string to an OffsetDateTime object
			OffsetDateTime dateTime = OffsetDateTime.parse(iso8601Date);
			// Format the date to the new format
			toReturn = dateTime.format(outputFormatter);
		}

		return toReturn;
	}

}
