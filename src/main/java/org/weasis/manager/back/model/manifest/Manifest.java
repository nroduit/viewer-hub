package org.weasis.manager.back.model.manifest;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import javax.validation.Valid;
import org.weasis.manager.back.model.presentation.Presentation;
import org.weasis.manager.back.model.property.ConnectorProperty;
import org.weasis.manager.back.model.selection.Selections;

/**
 * Manifest: used by Weasis to determine which studies, series or sop instances uids to
 * retrieve Corresponds to this validation file:
 * https://github.com/nroduit/Weasis/blob/master/weasis-dicom/weasis-dicom-explorer/src/main/resources/config/manifest.xsd
 */
@JacksonXmlRootElement(localName = "manifest")
public class Manifest implements Serializable {

	@Serial
	private static final long serialVersionUID = 5188895105209680366L;

	@JacksonXmlProperty(isAttribute = true)
	private final String xmlns = "http://www.weasis.org/xsd/2.5";

	@JacksonXmlProperty(isAttribute = true, localName = "xmlns:xsi")
	private final String xmlnsXsi = "http://www.w3.org/2001/XMLSchema-instance";

	@JacksonXmlElementWrapper(useWrapping = false)
	@JsonProperty("arcQuery")
	private List<ArcQuery> arcQueries;

	// TODO later: to validate with xml and implement
	private List<Presentation> presentations;

	// TODO later: to validate with xml and implement
	private List<Selections> selections;

	@JsonInclude(Include.NON_EMPTY)
	private String uid;

	public Manifest() {
		this.arcQueries = new ArrayList<>();
	}

	public List<ArcQuery> getArcQueries() {
		return arcQueries;
	}

	public void setArcQueries(List<ArcQuery> arcQueries) {
		this.arcQueries = arcQueries;
	}

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public List<Presentation> getPresentations() {
		return presentations;
	}

	public void setPresentations(List<Presentation> presentations) {
		this.presentations = presentations;
	}

	public List<Selections> getSelections() {
		return selections;
	}

	public void setSelections(List<Selections> selections) {
		this.selections = selections;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Manifest manifest = (Manifest) o;
		return Objects.equals(xmlns, manifest.xmlns) && Objects.equals(xmlnsXsi, manifest.xmlnsXsi)
				&& Objects.equals(arcQueries, manifest.arcQueries)
				&& Objects.equals(presentations, manifest.presentations)
				&& Objects.equals(selections, manifest.selections) && Objects.equals(uid, manifest.uid);
	}

	@Override
	public int hashCode() {
		return Objects.hash(xmlns, xmlnsXsi, arcQueries, presentations, selections, uid);
	}

	/**
	 * Check if the manifest contains patient id in the archive id in parameter
	 * @param patientId Patient Id to evaluate
	 * @param archiveId Archive Id to evaluate
	 * @return true if the manifest contains the patient id
	 */
	public boolean containsPatient(String patientId, String archiveId) {
		return this.arcQueries.stream()
			.anyMatch(aq -> Objects.equals(aq.getArcId(), archiveId) && aq.containsPatient(patientId));
	}

	/**
	 * Retrieve in the manifest the patient corresponding to the patient id and the
	 * archive id in parameter
	 * @param patientId Patient Id to evaluate
	 * @param archiveId Archive Id to evaluate
	 * @return Patient found
	 */
	public Patient retrievePatient(String patientId, String archiveId) {
		return this.arcQueries.stream()
			.filter(aq -> Objects.equals(aq.getArcId(), archiveId) && aq.containsPatient(patientId))
			.findFirst()
			.map(aqc -> aqc.retrievePatientFromPatientId(patientId))
			.orElse(null);
	}

	/**
	 * Update the manifest with the list of patients in parameter
	 * @param patients patients to add
	 * @param connector Connector property
	 */
	public void update(Set<Patient> patients, @Valid ConnectorProperty connector) {
		if (!patients.isEmpty()) {
			if (getArcQueries().isEmpty()
					|| getArcQueries().stream().noneMatch(aq -> Objects.equals(aq.getArcId(), connector.getId()))) {
				createAndAddNewArcQuery(connector);
			}

			getArcQueries().stream()
				.filter(aq -> Objects.equals(aq.getArcId(), connector.getId()))
				.findFirst()
				.ifPresent(arcQuery -> patients.forEach(patient -> {
					// Merge existing patient
					if (arcQuery.containsPatient(patient.getPatientID())) {
						arcQuery.getPatients()
							.stream()
							.filter(p -> Objects.equals(p.getPatientID(), patient.getPatientID()))
							.findFirst()
							.ifPresent(p -> p.merge(patient));
					}
					// Create new one
					else {
						arcQuery.getPatients().add(patient);
					}
				}));
		}
	}

	/**
	 * Create and fill new arc query
	 * @param connector Connector properties
	 */
	private void createAndAddNewArcQuery(ConnectorProperty connector) {
		ArcQuery arcQuery = new ArcQuery();
		// Arc id
		arcQuery.setArcId(connector.getId());
		// Base url
		arcQuery.setBaseUrl(connector.getWado().getUrl());
		// Web login
		String wadoLogin = connector.getWado().getLogin();
		String wadoPassword = connector.getWado().getPassword();
		if (wadoLogin != null && wadoPassword != null && !wadoLogin.isBlank() && !wadoPassword.isBlank()) {
			arcQuery.setWebLogin(Base64.getEncoder()
				.encodeToString("%s:%s".formatted(wadoLogin.trim(), wadoPassword.trim()).getBytes()));
		}
		// Require Only SOP InstanceUID
		arcQuery.setRequireOnlySOPInstanceUID(connector.getWado().getRequireOnlySOPInstanceUID() != null
				&& connector.getWado().getRequireOnlySOPInstanceUID());
		// Additional Parameters
		arcQuery.setAdditionnalParameters(connector.getWado().getAdditionnalParameters());
		// Override Dicom Tags List
		arcQuery.setOverrideDicomTags(connector.getWado().getOverrideDicomTags());
		// Http Tags
		arcQuery.setHttpTags(connector.getWado()
			.getHttpTags()
			.keySet()
			.stream()
			.map(k -> new HttpTag(k, connector.getWado().getHttpTags().get(k)))
			.collect(Collectors.toSet()));

		getArcQueries().add(arcQuery);
	}

	@Override
	public String toString() {
		return "Manifest{" + "\nxmlns='" + xmlns + '\'' + ", \nxmlnsXsi='" + xmlnsXsi + '\'' + ", \narcQueries="
				+ arcQueries + ", \npresentations=" + presentations + ", \nselections=" + selections + ", \nuid='" + uid
				+ '\'' + '}';
	}

}
