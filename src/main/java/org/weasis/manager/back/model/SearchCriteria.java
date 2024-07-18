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

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import org.weasis.manager.back.model.manifest.Patient;
import org.weasis.manager.back.model.validator.ExistingConnector;
import org.weasis.manager.back.util.StringUtil;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static org.weasis.core.util.StringUtil.deAccent;

@ExistingConnector
public abstract class SearchCriteria implements Serializable {

	@Serial
	private static final long serialVersionUID = 3062479886665643364L;

	private List<String> pro = new ArrayList<>();

	private String user;

	private String host;

	private String client;

	private String extCfg;

	private String config;

	private List<String> arg = new ArrayList<>();

	private LinkedHashSet<String> archive = new LinkedHashSet<>();

	// Patient request filters
	private LocalDateTime lowerDateTime;

	private LocalDateTime upperDateTime;

	private Integer mostRecentResults;

	private Set<String> modalitiesInStudy = new HashSet<>();

	private Set<String> containsInDescription = new HashSet<>();

	public LocalDateTime getLowerDateTime() {
		return this.lowerDateTime;
	}

	public void setLowerDateTime(LocalDateTime lowerDateTime) {
		this.lowerDateTime = lowerDateTime;
	}

	public LocalDateTime getUpperDateTime() {
		return this.upperDateTime;
	}

	public void setUpperDateTime(LocalDateTime upperDateTime) {
		this.upperDateTime = upperDateTime;
	}

	public Integer getMostRecentResults() {
		return this.mostRecentResults;
	}

	public void setMostRecentResults(Integer mostRecentResults) {
		this.mostRecentResults = mostRecentResults;
	}

	public Set<String> getModalitiesInStudy() {
		return this.modalitiesInStudy;
	}

	public void setModalitiesInStudy(Set<String> modalitiesInStudy) {
		this.modalitiesInStudy = StringUtil.splitCommaSeparatedValuesToList(modalitiesInStudy);
	}

	public Set<String> getContainsInDescription() {
		return this.containsInDescription;
	}

	public void setContainsInDescription(Set<String> containsInDescription) {
		this.containsInDescription = StringUtil.splitCommaSeparatedValuesToList(containsInDescription)
			.stream()
			.map(d -> deAccent(d).toLowerCase())
			.collect(Collectors.toSet());
	}

	public LinkedHashSet<String> getArchive() {
		return this.archive;
	}

	public void setArchive(LinkedHashSet<String> archive) {
		this.archive = (LinkedHashSet<String>) StringUtil.splitCommaSeparatedValuesToList(archive);
	}

	public List<String> getArg() {
		return this.arg;
	}

	public void setArg(List<String> arg) {
		this.arg = arg;
	}

	@JsonGetter("ext-cfg")
	public String getExtCfg() {
		return this.extCfg;
	}

	@JsonSetter("ext-cfg")
	public void setExtCfg(String extCfg) {
		this.extCfg = extCfg;
	}

	public String getConfig() {
		return this.config;
	}

	public void setConfig(String config) {
		this.config = config;
	}

	public String getHost() {
		return this.host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public String getUser() {
		return this.user;
	}

	public void setUser(String user) {
		this.user = user;
	}

	public String getClient() {
		return this.client;
	}

	public void setClient(String client) {
		this.client = client;
	}

	public List<String> getPro() {
		return this.pro;
	}

	public void setPro(List<String> pro) {
		this.pro = pro;
	}

	public Set<Patient> applyPatientRequestSearchCriteriaFilters(Set<Patient> patientsToFilter) {
		// modalitiesInStudy
		this.applyPatientRequestFilterModalitiesInStudy(patientsToFilter);

		// containsInDescription
		this.applyPatientRequestFilterContainsInDescription(patientsToFilter);

		// lowerDateTime
		this.applyPatientRequestFilterLowerDateTime(patientsToFilter);

		// upperDateTime
		this.applyPatientRequestFilterUpperDateTime(patientsToFilter);

		// mostRecentResults
		this.applyPatientRequestFilterMostRecentResults(patientsToFilter);

		// clean patients without studies
		return patientsToFilter.stream().filter(patient -> !patient.getStudies().isEmpty()).collect(Collectors.toSet());
	}

	private void applyPatientRequestFilterMostRecentResults(Set<Patient> patientsToFilter) {
		if (this.mostRecentResults != null) {
			patientsToFilter.stream()
				.filter(patient -> patient.getStudies().size() > this.mostRecentResults)
				.forEach(patient -> patient.setStudies(patient.getStudies()
					.stream()
					.filter(study -> study.getStudyDateTime() != null)
					.sorted((s1, s2) -> s2.getStudyDateTime().compareTo(s1.getStudyDateTime()))
					.limit(this.mostRecentResults)
					.collect(Collectors.toSet())));
		}
	}

	private void applyPatientRequestFilterUpperDateTime(Set<Patient> patientsToFilter) {
		if (this.upperDateTime != null) {
			patientsToFilter.forEach(patient -> patient.setStudies(patient.getStudies()
				.stream()
				.filter(study -> study.getStudyDateTime() != null)
				.filter(study -> study.getStudyDateTime().isBefore(this.upperDateTime))
				.collect(Collectors.toSet())));
		}
	}

	private void applyPatientRequestFilterLowerDateTime(Set<Patient> patientsToFilter) {
		if (this.lowerDateTime != null) {
			patientsToFilter.forEach(patient -> patient.setStudies(patient.getStudies()
				.stream()
				.filter(study -> study.getStudyDateTime() != null)
				.filter(study -> study.getStudyDateTime().isAfter(this.lowerDateTime))
				.collect(Collectors.toSet())));
		}
	}

	private void applyPatientRequestFilterContainsInDescription(Set<Patient> patientsToFilter) {
		if (!this.containsInDescription.isEmpty()) {
			patientsToFilter.forEach(patient -> patient.setStudies(patient.getStudies()
				.stream()
				.filter(study -> Objects.nonNull(study.getStudyDescription()) && !study.getStudyDescription().isBlank())
				.filter(study -> this.containsInDescription.stream()
					.anyMatch(description -> deAccent(study.getStudyDescription()).toLowerCase().contains(description)))
				.collect(Collectors.toSet())));
		}
	}

	private void applyPatientRequestFilterModalitiesInStudy(Set<Patient> patientsToFilter) {
		if (!this.modalitiesInStudy.isEmpty()) {
			patientsToFilter.forEach(patient -> patient.setStudies(patient.getStudies()
				.stream()
				.filter(study -> study.getSeries()
					.stream()
					.anyMatch(serie -> this.modalitiesInStudy.contains(serie.getModality())))
				.collect(Collectors.toSet())));
		}
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		SearchCriteria that = (SearchCriteria) o;
		return Objects.equals(this.pro, that.pro) && Objects.equals(this.user, that.user)
				&& Objects.equals(this.host, that.host) && Objects.equals(this.client, that.client)
				&& Objects.equals(this.extCfg, that.extCfg) && Objects.equals(this.config, that.config)
				&& Objects.equals(this.arg, that.arg) && Objects.equals(this.archive, that.archive)
				&& Objects.equals(this.lowerDateTime, that.lowerDateTime)
				&& Objects.equals(this.upperDateTime, that.upperDateTime)
				&& Objects.equals(this.mostRecentResults, that.mostRecentResults)
				&& Objects.equals(this.modalitiesInStudy, that.modalitiesInStudy)
				&& Objects.equals(this.containsInDescription, that.containsInDescription);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.pro, this.user, this.host, this.client, this.extCfg, this.config, this.arg,
				this.archive, this.lowerDateTime, this.upperDateTime, this.mostRecentResults, this.modalitiesInStudy,
				this.containsInDescription);
	}

	@Override
	public String toString() {
		return "SearchCriteria{" + "pro=" + this.pro + ", user='" + this.user + '\'' + ", host='" + this.host + '\''
				+ ", client='" + this.client + '\'' + ", extCfg='" + this.extCfg + '\'' + ", config='" + this.config
				+ '\'' + ", arg=" + this.arg + ", archive=" + this.archive + ", lowerDateTime=" + this.lowerDateTime
				+ ", upperDateTime=" + this.upperDateTime + ", mostRecentResults=" + this.mostRecentResults
				+ ", modalitiesInStudy=" + this.modalitiesInStudy + ", containsInDescription="
				+ this.containsInDescription + '}';
	}

}
