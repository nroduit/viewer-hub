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

	private String patientName;

	private LocalDateTime patientBirthDate;

	private LocalDateTime lowerDateTime;

	private LocalDateTime upperDateTime;

	private Integer mostRecentResults;

	private Set<String> modalitiesInStudy;

	private String viewerType;

	private Boolean diagnosticQuality;

	private Boolean keyImagesOnly;

	private Set<String> studyUID;

	private Set<String> accessionNumber;

	/**
	 * Constructor
	 */
	public WeasisIHESearchCriteria() {
		this.modalitiesInStudy = new HashSet<>();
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

	public LocalDateTime getLowerDateTime() {
		return lowerDateTime;
	}

	public void setLowerDateTime(LocalDateTime lowerDateTime) {
		this.lowerDateTime = lowerDateTime;
	}

	public LocalDateTime getUpperDateTime() {
		return upperDateTime;
	}

	public void setUpperDateTime(LocalDateTime upperDateTime) {
		this.upperDateTime = upperDateTime;
	}

	public Integer getMostRecentResults() {
		return mostRecentResults;
	}

	public void setMostRecentResults(Integer mostRecentResults) {
		this.mostRecentResults = mostRecentResults;
	}

	public Set<String> getModalitiesInStudy() {
		return modalitiesInStudy;
	}

	public void setModalitiesInStudy(Set<String> modalitiesInStudy) {
		this.modalitiesInStudy = StringUtil.splitCommaSeparatedValuesToList(modalitiesInStudy);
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
		WeasisIHESearchCriteria that = (WeasisIHESearchCriteria) o;
		return Objects.equals(requestType, that.requestType) && Objects.equals(patientID, that.patientID)
				&& Objects.equals(patientName, that.patientName)
				&& Objects.equals(patientBirthDate, that.patientBirthDate)
				&& Objects.equals(lowerDateTime, that.lowerDateTime)
				&& Objects.equals(upperDateTime, that.upperDateTime)
				&& Objects.equals(mostRecentResults, that.mostRecentResults)
				&& Objects.equals(modalitiesInStudy, that.modalitiesInStudy)
				&& Objects.equals(viewerType, that.viewerType)
				&& Objects.equals(diagnosticQuality, that.diagnosticQuality)
				&& Objects.equals(keyImagesOnly, that.keyImagesOnly) && Objects.equals(studyUID, that.studyUID)
				&& Objects.equals(accessionNumber, that.accessionNumber);
	}

	@Override
	public int hashCode() {
		return Objects.hash(requestType, patientID, patientName, patientBirthDate, lowerDateTime, upperDateTime,
				mostRecentResults, modalitiesInStudy, viewerType, diagnosticQuality, keyImagesOnly, studyUID,
				accessionNumber);
	}

	@Override
	public String toString() {
		return "WeasisIHESearchCriteria{}";
	}

}
