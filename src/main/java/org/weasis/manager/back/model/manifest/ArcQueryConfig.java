package org.weasis.manager.back.model.manifest;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import org.weasis.manager.back.model.presentation.Presentations;
import org.weasis.manager.back.model.selection.Selections;

@JsonPropertyOrder({ "arcQuery", "presentations", "selections" })
public class ArcQueryConfig implements Serializable {

	@Serial
	private static final long serialVersionUID = 4047107791709640501L;

	private ArcQuery arcQuery;

	// @JsonIgnore
	@JsonInclude(Include.NON_EMPTY)
	private Presentations presentations;

	// @JsonIgnore
	@JsonInclude(Include.NON_EMPTY)
	private Selections selections;

	public ArcQueryConfig() {
		this.arcQuery = new ArcQuery();
		this.presentations = new Presentations();
		this.selections = new Selections();
	}

	public ArcQuery getArcQuery() {
		return arcQuery;
	}

	public void setArcQuery(ArcQuery arcQuery) {
		this.arcQuery = arcQuery;
	}

	public Presentations getPresentations() {
		return presentations;
	}

	public void setPresentations(Presentations presentations) {
		this.presentations = presentations;
	}

	public Selections getSelections() {
		return selections;
	}

	public void setSelections(Selections selections) {
		this.selections = selections;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ArcQueryConfig that = (ArcQueryConfig) o;
		return Objects.equals(arcQuery, that.arcQuery) && Objects.equals(presentations, that.presentations)
				&& Objects.equals(selections, that.selections);
	}

	@Override
	public int hashCode() {
		return Objects.hash(arcQuery, presentations, selections);
	}

	public boolean containsPatient(String patientId) {
		return this.arcQuery.containsPatient(patientId);
	}

}
