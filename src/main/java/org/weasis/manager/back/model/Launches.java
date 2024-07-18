package org.weasis.manager.back.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import org.weasis.manager.back.entity.LaunchEntity;

import java.util.List;
import java.util.Objects;

@JacksonXmlRootElement(localName = "Launches")
public class Launches {

	private List<LaunchEntity> launchEntities;

	public Launches(List<LaunchEntity> launchEntities) {
		this.launchEntities = launchEntities;
	}

	@JacksonXmlProperty(localName = "Launch")
	@JacksonXmlElementWrapper(useWrapping = false)
	public List<LaunchEntity> getLaunchEntities() {
		return this.launchEntities;
	}

	public void setLaunchEntities(List<LaunchEntity> launchEntities) {
		this.launchEntities = launchEntities;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		Launches launches = (Launches) o;
		return Objects.equals(this.launchEntities, launches.launchEntities);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.launchEntities);
	}

}
