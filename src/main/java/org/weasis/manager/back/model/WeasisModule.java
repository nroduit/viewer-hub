package org.weasis.manager.back.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.io.Serial;
import java.io.Serializable;

public class WeasisModule implements Serializable {

	@Serial
	private static final long serialVersionUID = 6406133215322044079L;

	private Long id;

	private String name;

	public WeasisModule() {
	}

	public WeasisModule(Long id, String name) {
		this.id = id;
		this.name = name;
	}

	@JacksonXmlProperty(localName = "id")
	public Long getId() {
		return this.id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	@JacksonXmlProperty(localName = "name")
	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
