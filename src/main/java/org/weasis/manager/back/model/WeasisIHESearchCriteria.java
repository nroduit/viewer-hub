package org.weasis.manager.back.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.validation.constraints.NotBlank;
import org.weasis.manager.back.model.validator.IHERequiredParameter;

/**
 * Model which represents the search criteria when launching Weasis with a IHE query
 */
@IHERequiredParameter
public class WeasisIHESearchCriteria extends SearchCriteria {

  @NotBlank
  private String requestType;
  private String patientID;
  private String patientName;
  private LocalDateTime patientBirthDate;
  private LocalDateTime lowerDateTime;
  private LocalDateTime upperDateTime;
  private Integer mostRecentResults;
  private List<String> modalitiesInStudy;
  private String viewerType;
  private Boolean diagnosticQuality;
  private Boolean keyImagesOnly;
  private List<String> studyUID;
  private List<String> accessionNumber;

  /**
   * Constructor
   */
  public WeasisIHESearchCriteria() {
    this.modalitiesInStudy = new ArrayList<>();
    this.studyUID = new ArrayList<>();
    this.accessionNumber = new ArrayList<>();
  }

  public String getRequestType() {
    return requestType;
  }

  public void setRequestType(String requestType) {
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

  public List<String> getModalitiesInStudy() {
    return modalitiesInStudy;
  }

  public void setModalitiesInStudy(List<String> modalitiesInStudy) {
    this.modalitiesInStudy = modalitiesInStudy;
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

  public List<String> getStudyUID() {
    return studyUID;
  }

  public void setStudyUID(List<String> studyUID) {
    this.studyUID = studyUID;
  }

  public List<String> getAccessionNumber() {
    return accessionNumber;
  }

  public void setAccessionNumber(List<String> accessionNumber) {
    this.accessionNumber = accessionNumber;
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
    return Objects.equals(requestType, that.requestType) && Objects.equals(
        patientID, that.patientID) && Objects.equals(patientName, that.patientName)
        && Objects.equals(patientBirthDate, that.patientBirthDate)
        && Objects.equals(lowerDateTime, that.lowerDateTime) && Objects.equals(
        upperDateTime, that.upperDateTime) && Objects.equals(mostRecentResults,
        that.mostRecentResults) && Objects.equals(modalitiesInStudy, that.modalitiesInStudy)
        && Objects.equals(viewerType, that.viewerType) && Objects.equals(
        diagnosticQuality, that.diagnosticQuality) && Objects.equals(keyImagesOnly,
        that.keyImagesOnly) && Objects.equals(studyUID, that.studyUID)
        && Objects.equals(accessionNumber, that.accessionNumber);
  }

  @Override
  public int hashCode() {
    return Objects.hash(requestType, patientID, patientName, patientBirthDate, lowerDateTime,
        upperDateTime, mostRecentResults, modalitiesInStudy, viewerType, diagnosticQuality,
        keyImagesOnly, studyUID, accessionNumber);
  }

  @Override
  public String toString() {
    return "WeasisIHESearchCriteria{}";
  }
}
