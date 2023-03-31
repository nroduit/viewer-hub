package org.weasis.manager.back.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;

public enum WeasisPropertyType {

	// Weasis name
	WEASIS_NAME("weasis.name", "Name of the Weasis application");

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
