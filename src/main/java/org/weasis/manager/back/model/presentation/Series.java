package org.weasis.manager.back.model.presentation;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

public class Series implements Serializable {

	@Serial
	private static final long serialVersionUID = 7145588226339908745L;

	private List<Image> images;

	private String uuid;

	public List<Image> getImages() {
		return this.images;
	}

	public void setImages(List<Image> images) {
		this.images = images;
	}

	public String getUuid() {
		return this.uuid;
	}

	public void setUuid(String uuid) {
		this.uuid = uuid;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		Series series = (Series) o;
		return Objects.equals(this.images, series.images) && Objects.equals(this.uuid, series.uuid);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.images, this.uuid);
	}

}
