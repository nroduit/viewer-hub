package org.weasis.manager.back.model.presentation;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

public class Presentations implements Serializable {

	@Serial
	private static final long serialVersionUID = 9172281603976533127L;

	private List<Presentation> presentations;

	public List<Presentation> getPresentations() {
		return this.presentations;
	}

	public void setPresentations(List<Presentation> presentations) {
		this.presentations = presentations;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		Presentations that = (Presentations) o;
		return Objects.equals(this.presentations, that.presentations);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.presentations);
	}

}
