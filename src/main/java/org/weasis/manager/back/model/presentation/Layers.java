package org.weasis.manager.back.model.presentation;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

public class Layers implements Serializable {

	@Serial
	private static final long serialVersionUID = -6040987314353862080L;

	private List<Layer> layers;

	public List<Layer> getLayers() {
		return this.layers;
	}

	public void setLayers(List<Layer> layers) {
		this.layers = layers;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		Layers layers1 = (Layers) o;
		return Objects.equals(this.layers, layers1.layers);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.layers);
	}

}
