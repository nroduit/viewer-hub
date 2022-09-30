package org.weasis.manager.back.model.presentation;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class GraphicParam implements Serializable {

	@Serial
	private static final long serialVersionUID = 4822275955415308137L;

	private Paint paint;

	private GraphicLabel graphicLabel;

	private Layer layer;

	private Pts pts;

	public Paint getPaint() {
		return paint;
	}

	public void setPaint(Paint paint) {
		this.paint = paint;
	}

	public GraphicLabel getGraphicLabel() {
		return graphicLabel;
	}

	public void setGraphicLabel(GraphicLabel graphicLabel) {
		this.graphicLabel = graphicLabel;
	}

	public Layer getLayer() {
		return layer;
	}

	public void setLayer(Layer layer) {
		this.layer = layer;
	}

	public Pts getPts() {
		return pts;
	}

	public void setPts(Pts pts) {
		this.pts = pts;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		GraphicParam that = (GraphicParam) o;
		return Objects.equals(paint, that.paint) && Objects.equals(graphicLabel,
				that.graphicLabel) && Objects.equals(layer, that.layer) && Objects.equals(
				pts, that.pts);
	}

	@Override
	public int hashCode() {
		return Objects.hash(paint, graphicLabel, layer, pts);
	}
}
