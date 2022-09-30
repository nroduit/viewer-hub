package org.weasis.manager.back.model.manifest;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class HttpTag implements Serializable {

	@Serial
	private static final long serialVersionUID = -183104978124255949L;

	private String key;

	private String value;

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		HttpTag httpTag = (HttpTag) o;
		return Objects.equals(key, httpTag.key) && Objects.equals(value,
				httpTag.value);
	}

	@Override
	public int hashCode() {
		return Objects.hash(key, value);
	}
}
