package org.weasis.manager.back.model.manifest;

public class ArcQueryAdditionalParam {

	private HttpTag httpTag;

	private Message message;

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

}
