package org.weasis.manager.back.model.manifest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class Patient {

	private Set<Study> studies = new HashSet<>();

	private String patientID;

	private String patientName;

	private String issuerOfPatientID;

	private LocalDate patientBirthDate;

	private LocalTime patientBirthTime;

	private DicomPatientSex patientSex;

	public Patient() {
		this.studies = new HashSet<>();
	}

	public Patient(String patientID, String patientName, LocalDate patientBirthDate,
			DicomPatientSex patientSex) {
		this.patientID = patientID;
		this.patientName = patientName;
		this.patientBirthDate = patientBirthDate;
		this.patientSex = patientSex;
	}

	public Patient(String patientID, String patientName, String issuerOfPatientID,
			LocalDate patientBirthDate, LocalTime patientBirthTime, DicomPatientSex patientSex) {
		this.patientID = patientID;
		this.patientName = patientName;
		this.issuerOfPatientID = issuerOfPatientID;
		this.patientBirthDate = patientBirthDate;
		this.patientBirthTime = patientBirthTime;
		this.patientSex = patientSex;
	}

	public Set<Study> getStudies() {
		return studies;
	}

	public void setStudies(Set<Study> studies) {
		this.studies = studies;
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

	public String getIssuerOfPatientID() {
		return issuerOfPatientID;
	}

	public void setIssuerOfPatientID(String issuerOfPatientID) {
		this.issuerOfPatientID = issuerOfPatientID;
	}

	public LocalDate getPatientBirthDate() {
		return patientBirthDate;
	}

	public void setPatientBirthDate(LocalDate patientBirthDate) {
		this.patientBirthDate = patientBirthDate;
	}

	public LocalTime getPatientBirthTime() {
		return patientBirthTime;
	}

	public void setPatientBirthTime(LocalTime patientBirthTime) {
		this.patientBirthTime = patientBirthTime;
	}

	public DicomPatientSex getPatientSex() {
		return patientSex;
	}

	public void setPatientSex(DicomPatientSex patientSex) {
		this.patientSex = patientSex;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Patient patient = (Patient) o;
		return Objects.equals(studies, patient.studies) && Objects.equals(patientID,
				patient.patientID) && Objects.equals(patientName, patient.patientName)
				&& Objects.equals(issuerOfPatientID, patient.issuerOfPatientID)
				&& Objects.equals(patientBirthDate, patient.patientBirthDate)
				&& Objects.equals(patientBirthTime, patient.patientBirthTime)
				&& patientSex == patient.patientSex;
	}

	@Override
	public int hashCode() {
		return Objects.hash(studies, patientID, patientName, issuerOfPatientID, patientBirthDate,
				patientBirthTime, patientSex);
	}

	public void merge(Patient patientToMerge) {
		// Retrieve studies to merge that are already in the current patient
		Set<Study> studiesAlreadyInPatient = patientToMerge.getStudies()
				.stream()
				.filter(s -> studies.stream()
						.anyMatch(study -> Objects.equals(s.getStudyInstanceUID(), study.getStudyInstanceUID())))
				.collect(Collectors.toSet());
		// Retrieve studies to merge that are not already in the current patient
		Set<Study> studiesNotAlreadyInPatient =  patientToMerge.getStudies()
				.stream()
				.filter(s -> studies.stream()
						.noneMatch(study -> Objects.equals(s.getStudyInstanceUID(), study.getStudyInstanceUID())))
				.collect(Collectors.toSet());

		// Studies not in current patient: add directly the studies
		studies.addAll(studiesNotAlreadyInPatient);

		// Studies in current patient: retrieve the studies of the current patient
		// and merge them with the studies to merge
		studiesAlreadyInPatient.forEach(studyAlreadyInPatient -> {
			Optional<Study> optionalStudy = studies.stream().filter(
							s -> Objects.equals(s.getStudyInstanceUID(), studyAlreadyInPatient.getStudyInstanceUID()))
					.findFirst();
			if (optionalStudy.isPresent()) {
				Study study = optionalStudy.get();
				study.merge(studyAlreadyInPatient);
			}
		});
	}


}
