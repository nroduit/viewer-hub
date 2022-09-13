package org.weasis.manager.back.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.validation.constraints.NotNull;

/**
 * Model which represents the search criteria when launching Weasis
 */

@NotNull
public class WeasisSearchCriteria extends SearchCriteria {

  private List<String> patientID;
  private List<String> studyUID;
  private List<String> accessionNumber;
  private List<String> seriesUID;
  private List<String> objectUID;

  /**
   * Constructor
   */
  public WeasisSearchCriteria() {
    this.patientID = new ArrayList<>();
    this.studyUID = new ArrayList<>();
    this.accessionNumber = new ArrayList<>();
    this.seriesUID = new ArrayList<>();
    this.objectUID = new ArrayList<>();
  }

  public List<String> getPatientID() {
    return patientID;
  }

  public void setPatientID(List<String> patientID) {
    this.patientID = patientID;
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

  public List<String> getSeriesUID() {
    return seriesUID;
  }

  public void setSeriesUID(List<String> seriesUID) {
    this.seriesUID = seriesUID;
  }

  public List<String> getObjectUID() {
    return objectUID;
  }

  public void setObjectUID(List<String> objectUID) {
    this.objectUID = objectUID;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    WeasisSearchCriteria that = (WeasisSearchCriteria) o;
    return Objects.equals(patientID, that.patientID) && Objects.equals(studyUID,
        that.studyUID) && Objects.equals(accessionNumber, that.accessionNumber)
        && Objects.equals(seriesUID, that.seriesUID) && Objects.equals(objectUID,
        that.objectUID);
  }

  @Override
  public int hashCode() {
    return Objects.hash(patientID, studyUID, accessionNumber, seriesUID, objectUID);
  }

  @Override
  public String toString() {
    return "WeasisSearchCriteria{}";
  }
}
