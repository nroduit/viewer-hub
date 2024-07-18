package org.weasis.manager.back.model.presentation;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

public class References implements Serializable {

	@Serial
	private static final long serialVersionUID = -2546559956369669488L;

	private List<Series> series;

	public List<Series> getSeries() {
		return this.series;
	}

	public void setSeries(List<Series> series) {
		this.series = series;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		References that = (References) o;
		return Objects.equals(this.series, that.series);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.series);
	}

}
