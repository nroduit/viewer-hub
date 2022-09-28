package org.weasis.manager.back.model.manifest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class Study {

	private Set<Serie> series = new HashSet<>();

	private String studyInstanceUID;

	private String studyDescription;

	private LocalDate studyDate;

	private LocalTime studyTime;

	private String accessionNumber;

	private String studyID;

	private String referringPhysicianName;

	public Study() {
	}

	public Study(String studyInstanceUID, String studyDescription, LocalDate studyDate,
			LocalTime studyTime, String accessionNumber, String studyID, String referringPhysicianName) {
		this.studyInstanceUID = studyInstanceUID;
		this.studyDescription = studyDescription;
		this.studyDate = studyDate;
		this.studyTime = studyTime;
		this.accessionNumber = accessionNumber;
		this.studyID = studyID;
		this.referringPhysicianName = referringPhysicianName;
	}

	public Study(String studyInstanceUID, String studyDescription, LocalDate studyDate,
			String accessionNumber, String studyID, String referringPhysicianName) {
		this.studyInstanceUID = studyInstanceUID;
		this.studyDescription = studyDescription;
		this.studyDate = studyDate;
		this.accessionNumber = accessionNumber;
		this.studyID = studyID;
		this.referringPhysicianName = referringPhysicianName;
	}

	public Set<Serie> getSeries() {
		return series;
	}

	public void setSeries(Set<Serie> series) {
		this.series = series;
	}

	public String getStudyInstanceUID() {
		return studyInstanceUID;
	}

	public void setStudyInstanceUID(String studyInstanceUID) {
		this.studyInstanceUID = studyInstanceUID;
	}

	public String getStudyDescription() {
		return studyDescription;
	}

	public void setStudyDescription(String studyDescription) {
		this.studyDescription = studyDescription;
	}

	public LocalDate getStudyDate() {
		return studyDate;
	}

	public void setStudyDate(LocalDate studyDate) {
		this.studyDate = studyDate;
	}

	public LocalTime getStudyTime() {
		return studyTime;
	}

	public void setStudyTime(LocalTime studyTime) {
		this.studyTime = studyTime;
	}

	public String getAccessionNumber() {
		return accessionNumber;
	}

	public void setAccessionNumber(String accessionNumber) {
		this.accessionNumber = accessionNumber;
	}

	public String getStudyID() {
		return studyID;
	}

	public void setStudyID(String studyID) {
		this.studyID = studyID;
	}

	public String getReferringPhysicianName() {
		return referringPhysicianName;
	}

	public void setReferringPhysicianName(String referringPhysicianName) {
		this.referringPhysicianName = referringPhysicianName;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Study study = (Study) o;
		return Objects.equals(series, study.series) && Objects.equals(
				studyInstanceUID, study.studyInstanceUID) && Objects.equals(studyDescription,
				study.studyDescription) && Objects.equals(studyDate, study.studyDate)
				&& Objects.equals(studyTime, study.studyTime) && Objects.equals(
				accessionNumber, study.accessionNumber) && Objects.equals(studyID, study.studyID)
				&& Objects.equals(referringPhysicianName, study.referringPhysicianName);
	}

	@Override
	public int hashCode() {
		return Objects.hash(series, studyInstanceUID, studyDescription, studyDate, studyTime,
				accessionNumber, studyID, referringPhysicianName);
	}

	public void merge(Study studyToMerge) {
		// Retrieve series to merge that are already in the current study
		Set<Serie> seriesAlreadyInStudy = studyToMerge.getSeries()
				.stream()
				.filter(s -> series.stream()
						.anyMatch(serie -> Objects.equals(s.getSeriesInstanceUID(), serie.getSeriesInstanceUID())))
				.collect(Collectors.toSet());
		// Retrieve series to merge that are not already in the current study
		Set<Serie> seriesNotAlreadyInStudy =  studyToMerge.getSeries()
				.stream()
				.filter(s -> series.stream()
						.noneMatch(serie -> Objects.equals(s.getSeriesInstanceUID(), serie.getSeriesInstanceUID())))
				.collect(Collectors.toSet());

		// Series not in current study: add directly
		series.addAll(seriesNotAlreadyInStudy);

		// Series in current study: retrieve the series of the current study
		// and merge them with the series to merge
		seriesAlreadyInStudy.forEach(serieToMerge -> {
			Optional<Serie> optionalSerie = series.stream().filter(
							s -> Objects.equals(s.getSeriesInstanceUID(), serieToMerge.getSeriesInstanceUID()))
					.findFirst();
			if (optionalSerie.isPresent()) {
				Serie serie = optionalSerie.get();
				serie.merge(serieToMerge);
			}
		});
	}
}
