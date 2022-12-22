package org.weasis.manager.back.model.manifest;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Instance implements Serializable {

	@Serial
	private static final long serialVersionUID = 7225568734948080876L;

	@JacksonXmlProperty(isAttribute = true, localName = "SOPInstanceUID")
	private String sopInstanceUID;

	@JacksonXmlProperty(isAttribute = true, localName = "InstanceNumber")
	private Integer instanceNumber;

	@JacksonXmlProperty(isAttribute = true, localName = "DirectDownloadFile")
	// TODO later: not implemented yet
	private String directDownloadFile;

	public Instance(String sopInstanceUID, Integer instanceNumber) {
		this.sopInstanceUID = sopInstanceUID;
		this.instanceNumber = instanceNumber;
	}

	public String getSopInstanceUID() {
		return sopInstanceUID;
	}

	public void setSopInstanceUID(String sopInstanceUID) {
		this.sopInstanceUID = sopInstanceUID;
	}

	public Integer getInstanceNumber() {
		return instanceNumber;
	}

	public void setInstanceNumber(Integer instanceNumber) {
		this.instanceNumber = instanceNumber;
	}

	public String getDirectDownloadFile() {
		return directDownloadFile;
	}

	public void setDirectDownloadFile(String directDownloadFile) {
		this.directDownloadFile = directDownloadFile;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Instance instance = (Instance) o;
		return instanceNumber == instance.instanceNumber && Objects.equals(sopInstanceUID, instance.sopInstanceUID)
				&& Objects.equals(directDownloadFile, instance.directDownloadFile);
	}

	@Override
	public int hashCode() {
		return Objects.hash(sopInstanceUID, instanceNumber, directDownloadFile);
	}

	@Override
	public String toString() {
		return "Instance{" +
				"sopInstanceUID='" + sopInstanceUID + '\'' +
				", instanceNumber=" + instanceNumber +
				", directDownloadFile='" + directDownloadFile + '\'' +
				'}';
	}
}
