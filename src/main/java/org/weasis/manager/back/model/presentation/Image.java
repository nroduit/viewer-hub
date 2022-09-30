package org.weasis.manager.back.model.presentation;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Image implements Serializable {

	@Serial
	private static final long serialVersionUID = -6920111597427444569L;

	private String uuid;

	private String frames;

	public String getUuid() {
		return uuid;
	}

	public void setUuid(String uuid) {
		this.uuid = uuid;
	}

	public String getFrames() {
		return frames;
	}

	public void setFrames(String frames) {
		this.frames = frames;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Image image = (Image) o;
		return Objects.equals(uuid, image.uuid) && Objects.equals(frames,
				image.frames);
	}

	@Override
	public int hashCode() {
		return Objects.hash(uuid, frames);
	}
}
