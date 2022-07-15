package org.weasis.manager.back.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import java.io.Serializable;

public class WeasisModule implements Serializable {

	private static final long serialVersionUID = 1L;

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
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	@JacksonXmlProperty(localName = "name")
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
