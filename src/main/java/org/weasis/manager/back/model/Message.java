package org.weasis.manager.back.model;

import java.io.Serial;
import java.io.Serializable;

public class Message implements Serializable {

	@Serial
	private static final long serialVersionUID = -6985321657421271943L;

	private MessageLevel level;

	private MessageFormat format;

	private String text;

	public Message(MessageLevel level, MessageFormat format, String text) {
		this.level = level;
		this.format = format;
		this.text = text;
	}

	public MessageLevel getLevel() {
		return this.level;
	}

	public void setLevel(MessageLevel level) {
		this.level = level;
	}

	public MessageFormat getFormat() {
		return this.format;
	}

	public void setFormat(MessageFormat format) {
		this.format = format;
	}

	public String getText() {
		return this.text;
	}

	public void setText(String text) {
		this.text = text;
	}

}
