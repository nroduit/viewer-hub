package org.weasis.manager.back.model.presentation;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

public class Pts implements Serializable {

	@Serial
	private static final long serialVersionUID = -4803495697453126335L;

	private List<Pt> pts;

	public List<Pt> getPts() {
		return this.pts;
	}

	public void setPts(List<Pt> pts) {
		this.pts = pts;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		Pts pts1 = (Pts) o;
		return Objects.equals(this.pts, pts1.pts);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.pts);
	}

}
