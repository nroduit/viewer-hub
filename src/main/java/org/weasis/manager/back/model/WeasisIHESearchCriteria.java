package org.weasis.manager.back.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.weasis.manager.back.enums.IHERequestType;
import org.weasis.manager.back.model.validator.IHERequiredParameter;
import org.weasis.manager.back.util.StringUtil;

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
		return requestType;
	}

	public void setRequestType(IHERequestType requestType) {
		this.requestType = requestType;
	}

	public String getPatientID() {
		return patientID;
	}

	public void setPatientID(String patientID) {
		this.patientID = patientID;
	}

	public String getPatientName() {
		return patientName;
	}

	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}

	public LocalDateTime getPatientBirthDate() {
		return patientBirthDate;
	}

	public void setPatientBirthDate(LocalDateTime patientBirthDate) {
		this.patientBirthDate = patientBirthDate;
	}

	public String getViewerType() {
		return viewerType;
	}

	public void setViewerType(String viewerType) {
		this.viewerType = viewerType;
	}

	public Boolean getDiagnosticQuality() {
		return diagnosticQuality;
	}

	public void setDiagnosticQuality(Boolean diagnosticQuality) {
		this.diagnosticQuality = diagnosticQuality;
	}

	public Boolean getKeyImagesOnly() {
		return keyImagesOnly;
	}

	public void setKeyImagesOnly(Boolean keyImagesOnly) {
		this.keyImagesOnly = keyImagesOnly;
	}

	public Set<String> getStudyUID() {
		return studyUID;
	}

	public void setStudyUID(Set<String> studyUID) {
		this.studyUID = StringUtil.splitCommaSeparatedValuesToList(studyUID);
	}

	public Set<String> getAccessionNumber() {
		return accessionNumber;
	}

	public void setAccessionNumber(Set<String> accessionNumber) {
		this.accessionNumber = StringUtil.splitCommaSeparatedValuesToList(accessionNumber);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		if (!super.equals(o)) {
			return false;
		}
		WeasisIHESearchCriteria that = (WeasisIHESearchCriteria) o;
		return requestType == that.requestType && Objects.equals(patientID, that.patientID)
				&& Objects.equals(studyUID, that.studyUID) && Objects.equals(accessionNumber, that.accessionNumber)
				&& Objects.equals(patientName, that.patientName)
				&& Objects.equals(patientBirthDate, that.patientBirthDate)
				&& Objects.equals(viewerType, that.viewerType)
				&& Objects.equals(diagnosticQuality, that.diagnosticQuality)
				&& Objects.equals(keyImagesOnly, that.keyImagesOnly);
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.hashCode(), requestType, patientID, studyUID, accessionNumber, patientName,
				patientBirthDate, viewerType, diagnosticQuality, keyImagesOnly);
	}

	@Override
	public String toString() {
		return "\nWeasisIHESearchCriteria{\n" +
				super.toString() + "\n" +
				"requestType=" + requestType +
				",\npatientID='" + patientID + '\'' +
				",\nstudyUID=" + studyUID +
				",\naccessionNumber=" + accessionNumber +
				",\npatientName='" + patientName + '\'' +
				",\npatientBirthDate=" + patientBirthDate +
				",\nviewerType='" + viewerType + '\'' +
				",\ndiagnosticQuality=" + diagnosticQuality +
				",\nkeyImagesOnly=" + keyImagesOnly +
				'}';
	}
}
