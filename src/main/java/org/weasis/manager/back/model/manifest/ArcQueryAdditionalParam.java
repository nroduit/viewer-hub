package org.weasis.manager.back.model.manifest;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class ArcQueryAdditionalParam implements Serializable {

	@Serial
	private static final long serialVersionUID = -9146410213246076423L;

	@JsonInclude(Include.NON_NULL)
	private HttpTag httpTag;

	@JsonInclude(Include.NON_NULL)
	private Message message;

	@JsonProperty("Patient")
	private Patient patient;


	public HttpTag getHttpTag() {
		return httpTag;
	}

	public void setHttpTag(HttpTag httpTag) {
		this.httpTag = httpTag;
	}

	public Message getMessage() {
		return message;
	}

	public void setMessage(Message message) {
		this.message = message;
	}

	public Patient getPatient() {
		return patient;
	}

	public void setPatient(Patient patient) {
		this.patient = patient;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ArcQueryAdditionalParam that = (ArcQueryAdditionalParam) o;
		return Objects.equals(httpTag, that.httpTag) && Objects.equals(message,
				that.message) && Objects.equals(patient, that.patient);
	}

	@Override
	public int hashCode() {
		return Objects.hash(httpTag, message, patient);
	}
}
