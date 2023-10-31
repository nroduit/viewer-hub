package org.weasis.manager.back.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

@XmlRootElement(name = "weasisConfig")
@XmlAccessorType(XmlAccessType.FIELD)
public class WeasisConfig implements Serializable {

	@Serial
	private static final long serialVersionUID = 4557382173000579494L;

	@XmlElement(name = "id")
	private Long id;

	@XmlElement(name = "name")
	private String name;

	public WeasisConfig() {
	}

	public WeasisConfig(Long id, String name) {
		this.id = id;
		this.name = name;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		WeasisConfig that = (WeasisConfig) o;
		return Objects.equals(id, that.id) && Objects.equals(name, that.name);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, name);
	}

}
