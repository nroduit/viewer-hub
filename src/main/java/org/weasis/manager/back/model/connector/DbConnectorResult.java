package org.weasis.manager.back.model.connector;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Model which will contains db results
 */
public class DbConnectorResult {

	// Patient
	private String patientName;

	private String patientId;

	private LocalDate patientBirthDate;

	private String patientSex;

	// Study
	private String studyInstanceUid;

	private String studyId;

	private LocalDate studyDate;

	private String accessionNumber;

	private String referringPhysicianName;

	private String studyDescription;

	// Serie
	private String seriesInstanceUid;

	private String modality;

	private String seriesDescription;

	private Integer seriesNumber;

	// Instance
	private String sopInstanceUid;

	private Integer instanceNumber;

	public DbConnectorResult() {
	}

	public DbConnectorResult(String patientName, String patientId, LocalDate patientBirthDate,
			String patientSex, String studyInstanceUid, String studyId, LocalDate studyDate,
			String accessionNumber, String referringPhysicianName, String studyDescription,
			String seriesInstanceUid, String modality, String seriesDescription, Integer seriesNumber,
			String sopInstanceUid, Integer instanceNumber) {
		this.patientName = patientName;
		this.patientId = patientId;
		this.patientBirthDate = patientBirthDate;
		this.patientSex = patientSex;
		this.studyInstanceUid = studyInstanceUid;
		this.studyId = studyId;
		this.studyDate = studyDate;
		this.accessionNumber = accessionNumber;
		this.referringPhysicianName = referringPhysicianName;
		this.studyDescription = studyDescription;
		this.seriesInstanceUid = seriesInstanceUid;
		this.modality = modality;
		this.seriesDescription = seriesDescription;
		this.seriesNumber = seriesNumber;
		this.sopInstanceUid = sopInstanceUid;
		this.instanceNumber = instanceNumber;
	}

	public String getPatientName() {
		return patientName;
	}

	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}

	public String getPatientId() {
		return patientId;
	}

	public void setPatientId(String patientId) {
		this.patientId = patientId;
	}

	public LocalDate getPatientBirthDate() {
		return patientBirthDate;
	}

	public void setPatientBirthDate(LocalDate patientBirthDate) {
		this.patientBirthDate = patientBirthDate;
	}

	public String getPatientSex() {
		return patientSex;
	}

	public void setPatientSex(String patientSex) {
		this.patientSex = patientSex;
	}

	public String getStudyInstanceUid() {
		return studyInstanceUid;
	}

	public void setStudyInstanceUid(String studyInstanceUid) {
		this.studyInstanceUid = studyInstanceUid;
	}

	public String getStudyId() {
		return studyId;
	}

	public void setStudyId(String studyId) {
		this.studyId = studyId;
	}

	public LocalDate getStudyDate() {
		return studyDate;
	}

	public void setStudyDate(LocalDate studyDate) {
		this.studyDate = studyDate;
	}

	public String getAccessionNumber() {
		return accessionNumber;
	}

	public void setAccessionNumber(String accessionNumber) {
		this.accessionNumber = accessionNumber;
	}

	public String getReferringPhysicianName() {
		return referringPhysicianName;
	}

	public void setReferringPhysicianName(String referringPhysicianName) {
		this.referringPhysicianName = referringPhysicianName;
	}

	public String getStudyDescription() {
		return studyDescription;
	}

	public void setStudyDescription(String studyDescription) {
		this.studyDescription = studyDescription;
	}

	public String getSeriesInstanceUid() {
		return seriesInstanceUid;
	}

	public void setSeriesInstanceUid(String seriesInstanceUid) {
		this.seriesInstanceUid = seriesInstanceUid;
	}

	public String getModality() {
		return modality;
	}

	public void setModality(String modality) {
		this.modality = modality;
	}

	public String getSeriesDescription() {
		return seriesDescription;
	}

	public void setSeriesDescription(String seriesDescription) {
		this.seriesDescription = seriesDescription;
	}

	public Integer getSeriesNumber() {
		return seriesNumber;
	}

	public void setSeriesNumber(Integer seriesNumber) {
		this.seriesNumber = seriesNumber;
	}

	public String getSopInstanceUid() {
		return sopInstanceUid;
	}

	public void setSopInstanceUid(String sopInstanceUid) {
		this.sopInstanceUid = sopInstanceUid;
	}

	public Integer getInstanceNumber() {
		return instanceNumber;
	}

	public void setInstanceNumber(Integer instanceNumber) {
		this.instanceNumber = instanceNumber;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		DbConnectorResult that = (DbConnectorResult) o;
		return Objects.equals(patientName, that.patientName) && Objects.equals(patientId, that.patientId)
				&& Objects.equals(patientBirthDate, that.patientBirthDate)
				&& Objects.equals(patientSex, that.patientSex)
				&& Objects.equals(studyInstanceUid, that.studyInstanceUid) && Objects.equals(studyId, that.studyId)
				&& Objects.equals(studyDate, that.studyDate) && Objects.equals(accessionNumber, that.accessionNumber)
				&& Objects.equals(referringPhysicianName, that.referringPhysicianName)
				&& Objects.equals(studyDescription, that.studyDescription)
				&& Objects.equals(seriesInstanceUid, that.seriesInstanceUid) && Objects.equals(modality, that.modality)
				&& Objects.equals(seriesDescription, that.seriesDescription)
				&& Objects.equals(seriesNumber, that.seriesNumber)
				&& Objects.equals(sopInstanceUid, that.sopInstanceUid)
				&& Objects.equals(instanceNumber, that.instanceNumber);
	}

	@Override
	public int hashCode() {
		return Objects.hash(patientName, patientId, patientBirthDate, patientSex, studyInstanceUid, studyId, studyDate,
				accessionNumber, referringPhysicianName, studyDescription, seriesInstanceUid, modality,
				seriesDescription, seriesNumber, sopInstanceUid, instanceNumber);
	}

}
