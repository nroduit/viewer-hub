package org.weasis.manager.back.model.manifest;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class ArcQuery {

	private Set<ArcQueryAdditionalParam> arcQueryAdditionalParams;

	private String arcId;

	private String baseUrl;

	private String webLogin;

	private boolean requireOnlySOPInstanceUID;

	private String additionnalParameters;

	private String overrideDicomTagsList;

	public ArcQuery() {
		this.arcQueryAdditionalParams = new HashSet<>();
	}

	public Set<ArcQueryAdditionalParam> getArcQueryAdditionalParams() {
		return arcQueryAdditionalParams;
	}

	public void setArcQueryAdditionalParams(Set<ArcQueryAdditionalParam> arcQueryAdditionalParams) {
		this.arcQueryAdditionalParams = arcQueryAdditionalParams;
	}

	public String getArcId() {
		return arcId;
	}

	public void setArcId(String arcId) {
		this.arcId = arcId;
	}

	public String getBaseUrl() {
		return baseUrl;
	}

	public void setBaseUrl(String baseUrl) {
		this.baseUrl = baseUrl;
	}

	public String getWebLogin() {
		return webLogin;
	}

	public void setWebLogin(String webLogin) {
		this.webLogin = webLogin;
	}

	public boolean isRequireOnlySOPInstanceUID() {
		return requireOnlySOPInstanceUID;
	}

	public void setRequireOnlySOPInstanceUID(boolean requireOnlySOPInstanceUID) {
		this.requireOnlySOPInstanceUID = requireOnlySOPInstanceUID;
	}

	public String getAdditionnalParameters() {
		return additionnalParameters;
	}

	public void setAdditionnalParameters(String additionnalParameters) {
		this.additionnalParameters = additionnalParameters;
	}

	public String getOverrideDicomTagsList() {
		return overrideDicomTagsList;
	}

	public void setOverrideDicomTagsList(String overrideDicomTagsList) {
		this.overrideDicomTagsList = overrideDicomTagsList;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ArcQuery arcQuery = (ArcQuery) o;
		return requireOnlySOPInstanceUID == arcQuery.requireOnlySOPInstanceUID
				&& Objects.equals(arcQueryAdditionalParams, arcQuery.arcQueryAdditionalParams)
				&& Objects.equals(arcId, arcQuery.arcId) && Objects.equals(baseUrl,
				arcQuery.baseUrl) && Objects.equals(webLogin, arcQuery.webLogin)
				&& Objects.equals(additionnalParameters, arcQuery.additionnalParameters)
				&& Objects.equals(overrideDicomTagsList, arcQuery.overrideDicomTagsList);
	}

	@Override
	public int hashCode() {
		return Objects.hash(arcQueryAdditionalParams, arcId, baseUrl, webLogin,
				requireOnlySOPInstanceUID,
				additionnalParameters, overrideDicomTagsList);
	}

	public boolean containsPatient(String patientId) {
		return this.arcQueryAdditionalParams.stream().anyMatch(
				aqap -> aqap.getPatient() != null && Objects.equals(aqap.getPatient().getPatientID(), patientId));
	}

	public Patient retrievePatientFromPatientId(String patientId) {
		return this.arcQueryAdditionalParams.stream()
				.filter(aqap -> aqap.getPatient() != null
						&& Objects.equals(aqap.getPatient().getPatientID(), patientId))
				.findFirst().map(ArcQueryAdditionalParam::getPatient).orElse(null);
	}

}
