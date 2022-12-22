package org.weasis.manager.back.model;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import javax.validation.constraints.NotNull;
import org.weasis.manager.back.util.StringUtil;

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
		return patientID;
	}

	public void setPatientID(Set<String> patientID) {
		this.patientID = StringUtil.splitCommaSeparatedValuesToList(patientID);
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

	public Set<String> getSeriesUID() {
		return seriesUID;
	}

	public void setSeriesUID(Set<String> seriesUID) {
		this.seriesUID = StringUtil.splitCommaSeparatedValuesToList(seriesUID);
	}

	public Set<String> getObjectUID() {
		return objectUID;
	}

	public void setObjectUID(Set<String> objectUID) {
		this.objectUID = StringUtil.splitCommaSeparatedValuesToList(objectUID);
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
		WeasisSearchCriteria that = (WeasisSearchCriteria) o;
		return Objects.equals(patientID, that.patientID) && Objects.equals(studyUID, that.studyUID)
				&& Objects.equals(accessionNumber, that.accessionNumber) && Objects.equals(seriesUID, that.seriesUID)
				&& Objects.equals(objectUID, that.objectUID);
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.hashCode(), patientID, studyUID, accessionNumber, seriesUID, objectUID);
	}

	@Override
	public String toString() {
		return "\nWeasisSearchCriteria{\n" +
				super.toString() + "\n" +
				"patientID=" + patientID +
				",\nstudyUID=" + studyUID +
				",\naccessionNumber=" + accessionNumber +
				",\nseriesUID=" + seriesUID +
				",\nobjectUID=" + objectUID +
				'}';
	}
}
