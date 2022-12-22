package org.weasis.manager.back.model.manifest;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Message implements Serializable {

	@Serial
	private static final long serialVersionUID = -8487414037601387790L;

	private String title;

	private String description;

	private ErrorSeverity errorSeverity;

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public ErrorSeverity getErrorSeverity() {
		return errorSeverity;
	}

	public void setErrorSeverity(ErrorSeverity errorSeverity) {
		this.errorSeverity = errorSeverity;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Message message = (Message) o;
		return Objects.equals(title, message.title) && Objects.equals(description, message.description)
				&& errorSeverity == message.errorSeverity;
	}

	@Override
	public int hashCode() {
		return Objects.hash(title, description, errorSeverity);
	}

	@Override
	public String toString() {
		return "Message{" +
				"title='" + title + '\'' +
				", description='" + description + '\'' +
				", errorSeverity=" + errorSeverity +
				'}';
	}
}
