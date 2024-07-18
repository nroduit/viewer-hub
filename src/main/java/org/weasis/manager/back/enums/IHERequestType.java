package org.weasis.manager.back.enums;

import java.util.Arrays;
import java.util.Objects;

public enum IHERequestType {

	STUDY("STUDY"), PATIENT("PATIENT");

	private final String code;

	IHERequestType(String code) {
		this.code = code;
	}

	public String getCode() {
		return this.code;
	}

	public static IHERequestType fromCode(String code) {
		if (code != null) {
			return Arrays.stream(IHERequestType.values())
				.filter(i -> Objects.equals(code.trim(), i.getCode()))
				.findFirst()
				.orElse(null);
		}
		return null;
	}

}
