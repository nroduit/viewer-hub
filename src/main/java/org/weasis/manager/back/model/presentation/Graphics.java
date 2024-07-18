package org.weasis.manager.back.model.presentation;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

public class Graphics implements Serializable {

	@Serial
	private static final long serialVersionUID = 1101659832381953119L;

	private List<Graphic> anyOfGraphicTypes;

	public List<Graphic> getAnyOfGraphicTypes() {
		return this.anyOfGraphicTypes;
	}

	public void setAnyOfGraphicTypes(List<Graphic> anyOfGraphicTypes) {
		this.anyOfGraphicTypes = anyOfGraphicTypes;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		Graphics graphics = (Graphics) o;
		return Objects.equals(this.anyOfGraphicTypes, graphics.anyOfGraphicTypes);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.anyOfGraphicTypes);
	}

}
