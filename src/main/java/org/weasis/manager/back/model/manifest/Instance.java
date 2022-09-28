package org.weasis.manager.back.model.manifest;

import java.util.Objects;

public class Instance {

	private String sopInstanceUID;

	private int instanceNumber;

	private String directDownloadFile;


	public Instance(String sopInstanceUID, int instanceNumber) {
		this.sopInstanceUID = sopInstanceUID;
		this.instanceNumber = instanceNumber;
	}

	public String getSopInstanceUID() {
		return sopInstanceUID;
	}

	public void setSopInstanceUID(String sopInstanceUID) {
		this.sopInstanceUID = sopInstanceUID;
	}

	public int getInstanceNumber() {
		return instanceNumber;
	}

	public void setInstanceNumber(int instanceNumber) {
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
		return instanceNumber == instance.instanceNumber && Objects.equals(sopInstanceUID,
				instance.sopInstanceUID) && Objects.equals(directDownloadFile,
				instance.directDownloadFile);
	}

	@Override
	public int hashCode() {
		return Objects.hash(sopInstanceUID, instanceNumber, directDownloadFile);
	}
}
