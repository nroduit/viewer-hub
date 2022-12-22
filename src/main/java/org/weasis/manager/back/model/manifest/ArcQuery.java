package org.weasis.manager.back.model.manifest;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.springframework.validation.annotation.Validated;
import org.weasis.manager.back.util.StringUtil;

@Validated
@JsonPropertyOrder({ "httpTags", "patients" })
public class ArcQuery implements Serializable {

	@Serial
	private static final long serialVersionUID = -5561644584316122648L;

	@JacksonXmlElementWrapper(useWrapping = false)
	@JsonProperty("Patient")
	private Set<Patient> patients;

	@JacksonXmlElementWrapper(useWrapping = false)
	@JsonProperty("httpTag")
	private Set<HttpTag> httpTags;

	@JacksonXmlElementWrapper(useWrapping = false)
	private Set<Message> messages;

	@JacksonXmlProperty(isAttribute = true, localName = "arcId")
	private String arcId;

	@JacksonXmlProperty(isAttribute = true, localName = "baseUrl")
	private String baseUrl = "";

	@JacksonXmlProperty(isAttribute = true, localName = "webLogin")
	private String webLogin;

	@JacksonXmlProperty(isAttribute = true, localName = "requireOnlySOPInstanceUID")
	private boolean requireOnlySOPInstanceUID;

	@JacksonXmlProperty(isAttribute = true, localName = "additionnalParameters")
	private String additionnalParameters;

	@JacksonXmlProperty(isAttribute = true, localName = "overrideDicomTagsList")
	private String overrideDicomTagsList;

	@JsonIgnore
	private Set<String> overrideDicomTags;

	public ArcQuery() {
		this.patients = new HashSet<>();
		this.httpTags = new HashSet<>();
		this.messages = new HashSet<>();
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

	public Set<Patient> getPatients() {
		return patients;
	}

	public void setPatients(Set<Patient> patients) {
		this.patients = patients;
	}

	public Set<HttpTag> getHttpTags() {
		return httpTags;
	}

	public void setHttpTags(Set<HttpTag> httpTags) {
		this.httpTags = httpTags;
	}

	public Set<Message> getMessages() {
		return messages;
	}

	public void setMessages(Set<Message> messages) {
		this.messages = messages;
	}

	public String getOverrideDicomTagsList() {
		return overrideDicomTags != null && !overrideDicomTags.isEmpty()
				? String.join(StringUtil.COMMA, overrideDicomTags) : null;
	}

	public void setOverrideDicomTagsList(String overrideDicomTagsList) {
		this.overrideDicomTagsList = overrideDicomTagsList;
	}

	public Set<String> getOverrideDicomTags() {
		return overrideDicomTags;
	}

	public void setOverrideDicomTags(Set<String> overrideDicomTags) {
		this.overrideDicomTags = overrideDicomTags;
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
				&& Objects.equals(patients, arcQuery.patients) && Objects.equals(httpTags, arcQuery.httpTags)
				&& Objects.equals(messages, arcQuery.messages) && Objects.equals(arcId, arcQuery.arcId)
				&& Objects.equals(baseUrl, arcQuery.baseUrl) && Objects.equals(webLogin, arcQuery.webLogin)
				&& Objects.equals(additionnalParameters, arcQuery.additionnalParameters)
				&& Objects.equals(overrideDicomTagsList, arcQuery.overrideDicomTagsList);
	}

	@Override
	public int hashCode() {
		return Objects.hash(patients, httpTags, messages, arcId, baseUrl, webLogin, requireOnlySOPInstanceUID,
				additionnalParameters, overrideDicomTagsList);
	}

	/**
	 * Check if the arc query contains patient id in parameter
	 * @param patientId Patient Id to evaluate
	 * @return true if the arc query contains the patient id
	 */
	public boolean containsPatient(String patientId) {
		return patients.stream()
				.anyMatch(patient -> patient != null && Objects.equals(patient.getPatientID(), patientId));
	}

	/**
	 * Retrieve in the arc query the patient corresponding to the patient id in parameter
	 * @param patientId Patient Id to evaluate
	 * @return Patient found
	 */
	public Patient retrievePatientFromPatientId(String patientId) {
		return patients.stream().filter(patient -> patient != null && Objects.equals(patient.getPatientID(), patientId))
				.findFirst().orElse(null);
	}

	@Override
	public String toString() {
		return "ArcQuery{" +
				"patients=" + patients +
				", httpTags=" + httpTags +
				", messages=" + messages +
				", arcId='" + arcId + '\'' +
				", baseUrl='" + baseUrl + '\'' +
				", webLogin='" + webLogin + '\'' +
				", requireOnlySOPInstanceUID=" + requireOnlySOPInstanceUID +
				", additionnalParameters='" + additionnalParameters + '\'' +
				", overrideDicomTagsList='" + overrideDicomTagsList + '\'' +
				", overrideDicomTags=" + overrideDicomTags +
				'}';
	}
}
