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

import org.weasis.manager.back.enums.IHERequestType;
import org.weasis.manager.back.model.validator.IHERequiredParameter;
import org.weasis.manager.back.util.StringUtil;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Model which represents the search criteria when launching Weasis with a IHE query
 */
@IHERequiredParameter
public class WeasisIHESearchCriteria extends SearchCriteria {

	private IHERequestType requestType;

	private String patientID;

	private Set<String> studyUID;

	private Set<String> accessionNumber;

	// Not handle yet
	private String patientName;

	// Not handle yet
	private LocalDateTime patientBirthDate;

	// Not handle yet
	private String viewerType;

	// Not handle yet
	private Boolean diagnosticQuality;

	// Not handle yet
	private Boolean keyImagesOnly;

	/**
	 * Constructor
	 */
	public WeasisIHESearchCriteria() {

		this.studyUID = new HashSet<>();
		this.accessionNumber = new HashSet<>();
	}

	public IHERequestType getRequestType() {
		return this.requestType;
	}

	public void setRequestType(IHERequestType requestType) {
		this.requestType = requestType;
	}

	public String getPatientID() {
		return this.patientID;
	}

	public void setPatientID(String patientID) {
		this.patientID = patientID;
	}

	public String getPatientName() {
		return this.patientName;
	}

	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}

	public LocalDateTime getPatientBirthDate() {
		return this.patientBirthDate;
	}

	public void setPatientBirthDate(LocalDateTime patientBirthDate) {
		this.patientBirthDate = patientBirthDate;
	}

	public String getViewerType() {
		return this.viewerType;
	}

	public void setViewerType(String viewerType) {
		this.viewerType = viewerType;
	}

	public Boolean getDiagnosticQuality() {
		return this.diagnosticQuality;
	}

	public void setDiagnosticQuality(Boolean diagnosticQuality) {
		this.diagnosticQuality = diagnosticQuality;
	}

	public Boolean getKeyImagesOnly() {
		return this.keyImagesOnly;
	}

	public void setKeyImagesOnly(Boolean keyImagesOnly) {
		this.keyImagesOnly = keyImagesOnly;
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
		WeasisIHESearchCriteria that = (WeasisIHESearchCriteria) o;
		return this.requestType == that.requestType && Objects.equals(this.patientID, that.patientID)
				&& Objects.equals(this.studyUID, that.studyUID)
				&& Objects.equals(this.accessionNumber, that.accessionNumber)
				&& Objects.equals(this.patientName, that.patientName)
				&& Objects.equals(this.patientBirthDate, that.patientBirthDate)
				&& Objects.equals(this.viewerType, that.viewerType)
				&& Objects.equals(this.diagnosticQuality, that.diagnosticQuality)
				&& Objects.equals(this.keyImagesOnly, that.keyImagesOnly);
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.hashCode(), this.requestType, this.patientID, this.studyUID, this.accessionNumber,
				this.patientName, this.patientBirthDate, this.viewerType, this.diagnosticQuality, this.keyImagesOnly);
	}

	@Override
	public String toString() {
		return "\nWeasisIHESearchCriteria{\n" + super.toString() + "\n" + "requestType=" + this.requestType
				+ ",\npatientID='" + this.patientID + '\'' + ",\nstudyUID=" + this.studyUID + ",\naccessionNumber="
				+ this.accessionNumber + ",\npatientName='" + this.patientName + '\'' + ",\npatientBirthDate="
				+ this.patientBirthDate + ",\nviewerType='" + this.viewerType + '\'' + ",\ndiagnosticQuality="
				+ this.diagnosticQuality + ",\nkeyImagesOnly=" + this.keyImagesOnly + '}';
	}

}
