package org.weasis.manager.back.model.presentation;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Paint implements Serializable {

	@Serial
	private static final long serialVersionUID = 7677716039556427848L;

	private String rgb;

	public String getRgb() {
		return this.rgb;
	}

	public void setRgb(String rgb) {
		this.rgb = rgb;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		Paint paint = (Paint) o;
		return Objects.equals(this.rgb, paint.rgb);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.rgb);
	}

}
