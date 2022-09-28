package org.weasis.manager.back.model.manifest;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.weasis.manager.back.model.property.ConnectorProperty;

/**
 * Manifest: used by Weasis to determine which studies, series or sop instances uids to
 * retrieve Corresponds to this validation file:
 * https://github.com/nroduit/Weasis/blob/master/weasis-dicom/weasis-dicom-explorer/src/main/resources/config/manifest.xsd
 */
public class Manifest {

	private List<ArcQueryConfig> arcQueries;

	private String uid;

	public Manifest() {
		this.arcQueries = new ArrayList<>();
	}

	public List<ArcQueryConfig> getArcQueries() {
		return arcQueries;
	}

	public void setArcQueries(List<ArcQueryConfig> arcQueries) {
		this.arcQueries = arcQueries;
	}

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public boolean containsPatient(String patientId, String archiveId) {
		return this.arcQueries.stream().anyMatch(aq -> aq.getArcQuery() != null
				&& Objects.equals(aq.getArcQuery().getArcId(), archiveId) && aq.containsPatient(patientId));
	}

	public Patient retrievePatient(String patientId, String archiveId) {
		return this.arcQueries.stream()
				.filter(aq -> aq.getArcQuery() != null && Objects.equals(aq.getArcQuery().getArcId(), archiveId)
						&& aq.containsPatient(patientId))
				.findFirst().map(aqc -> aqc.getArcQuery().retrievePatientFromPatientId(patientId)).orElse(null);
	}

	public void update(Set<Patient> patients, ConnectorProperty connector) {
		if (!patients.isEmpty()) {
			if (getArcQueries().isEmpty() || getArcQueries().stream()
					.noneMatch(aq -> Objects.equals(aq.getArcQuery().getArcId(), connector.getId()))) {
				ArcQueryConfig arcQueryConfig = new ArcQueryConfig();
				arcQueryConfig.getArcQuery().setArcId(connector.getId());
				getArcQueries().add(arcQueryConfig);
			}

			getArcQueries().stream().filter(aq -> Objects.equals(aq.getArcQuery().getArcId(), connector.getId()))
					.findFirst().ifPresent(arcQueryConfig -> patients.forEach(patient -> {
						// Merge existing patient
						if (arcQueryConfig.getArcQuery().containsPatient(patient.getPatientID())) {
							arcQueryConfig.getArcQuery().getArcQueryAdditionalParams().stream().filter(
									aqap -> Objects.equals(aqap.getPatient().getPatientID(), patient.getPatientID()))
									.findFirst().ifPresent(arcQueryAdditionalParam -> arcQueryAdditionalParam
											.getPatient().merge(patient));
						}
						// Create new one
						else {
							ArcQueryAdditionalParam arcQueryAdditionalParam = new ArcQueryAdditionalParam();
							arcQueryAdditionalParam.setPatient(patient);
							arcQueryConfig.getArcQuery().getArcQueryAdditionalParams().add(arcQueryAdditionalParam);
						}
					}));
		}
	}

}
