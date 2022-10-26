package org.weasis.manager.back.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;

public class DateTimeUtil {

	private DateTimeUtil() {
	}

	public static LocalDate toLocalDate(Date dateToTransform) {
		return dateToTransform != null ? dateToTransform.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
				: null;
	}

	public static LocalTime toLocalTime(Date dateToTransform) {
		return dateToTransform != null
				? LocalDateTime.ofInstant(dateToTransform.toInstant(), ZoneId.systemDefault()).toLocalTime() : null;
	}

	public static LocalDateTime toLocalDateTime(LocalDate localDate, LocalTime localTime) {
		return localDate != null && localTime != null ? localTime.atDate(localDate)
				: localDate != null ? localDate.atStartOfDay() : null;
	}

}
