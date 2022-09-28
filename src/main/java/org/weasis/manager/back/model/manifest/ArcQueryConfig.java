package org.weasis.manager.back.model.manifest;

import org.weasis.manager.back.model.presentation.Presentations;
import org.weasis.manager.back.model.selection.Selections;

public class ArcQueryConfig {

	private ArcQuery arcQuery;

	private Presentations presentations;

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

	public boolean containsPatient(String patientId){
		return this.arcQuery.containsPatient(patientId);
	}

}
