/*
 *
 *  * Copyright (c) 2022-20xx Weasis Team and other contributors.
 *  *
 *  * This program and the accompanying materials are made available under the terms of the Eclipse
 *  * Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  * License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *  *
 *  * SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.weasis.manager.back.model;

import jakarta.validation.constraints.NotNull;
import org.weasis.manager.back.util.StringUtil;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Model which represents the search criteria when launching Weasis
 */

@NotNull
public class WeasisSearchCriteria extends SearchCriteria {

	private Set<String> patientID;

	private Set<String> studyUID;

	private Set<String> accessionNumber;

	private Set<String> seriesUID;

	private Set<String> objectUID;

	/**
	 * Constructor
	 */
	public WeasisSearchCriteria() {
		this.patientID = new HashSet<>();
		this.studyUID = new HashSet<>();
		this.accessionNumber = new HashSet<>();
		this.seriesUID = new HashSet<>();
		this.objectUID = new HashSet<>();
	}

	public Set<String> getPatientID() {
		return this.patientID;
	}

	public void setPatientID(Set<String> patientID) {
		this.patientID = StringUtil.splitCommaSeparatedValuesToList(patientID);
	}

	public Set<String> getStudyUID() {
		return this.studyUID;
	}

	public void setStudyUID(Set<String> studyUID) {
		this.studyUID = StringUtil.splitCommaSeparatedValuesToList(studyUID);
	}

	public Set<String> getAccessionNumber() {
		return this.accessionNumber;
	}

	public void setAccessionNumber(Set<String> accessionNumber) {
		this.accessionNumber = StringUtil.splitCommaSeparatedValuesToList(accessionNumber);
	}

	public Set<String> getSeriesUID() {
		return this.seriesUID;
	}

	public void setSeriesUID(Set<String> seriesUID) {
		this.seriesUID = StringUtil.splitCommaSeparatedValuesToList(seriesUID);
	}

	public Set<String> getObjectUID() {
		return this.objectUID;
	}

	public void setObjectUID(Set<String> objectUID) {
		this.objectUID = StringUtil.splitCommaSeparatedValuesToList(objectUID);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		if (!super.equals(o)) {
			return false;
		}
		WeasisSearchCriteria that = (WeasisSearchCriteria) o;
		return Objects.equals(this.patientID, that.patientID) && Objects.equals(this.studyUID, that.studyUID)
				&& Objects.equals(this.accessionNumber, that.accessionNumber)
				&& Objects.equals(this.seriesUID, that.seriesUID) && Objects.equals(this.objectUID, that.objectUID);
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.hashCode(), this.patientID, this.studyUID, this.accessionNumber, this.seriesUID,
				this.objectUID);
	}

	@Override
	public String toString() {
		return "\nWeasisSearchCriteria{\n" + super.toString() + "\n" + "patientID=" + this.patientID + ",\nstudyUID="
				+ this.studyUID + ",\naccessionNumber=" + this.accessionNumber + ",\nseriesUID=" + this.seriesUID
				+ ",\nobjectUID=" + this.objectUID + '}';
	}

}
