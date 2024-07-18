package org.weasis.manager.back.model.selection;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

public class Selections implements Serializable {

	@Serial
	private static final long serialVersionUID = -1462512656138305645L;

	private List<Selection> selections;

	public List<Selection> getSelections() {
		return this.selections;
	}

	public void setSelections(List<Selection> selections) {
		this.selections = selections;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		Selections that = (Selections) o;
		return Objects.equals(this.selections, that.selections);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.selections);
	}

}
