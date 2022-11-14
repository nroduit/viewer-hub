package org.weasis.manager.back.model.presentation;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Layer implements Serializable {

	@Serial
	private static final long serialVersionUID = -4989856695509727871L;

	private String uuid;

	private String type;

	private String locked;

	private String visible;

	private String level;

	private String name;

	private String selectable;

	public String getUuid() {
		return uuid;
	}

	public void setUuid(String uuid) {
		this.uuid = uuid;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getLocked() {
		return locked;
	}

	public void setLocked(String locked) {
		this.locked = locked;
	}

	public String getVisible() {
		return visible;
	}

	public void setVisible(String visible) {
		this.visible = visible;
	}

	public String getLevel() {
		return level;
	}

	public void setLevel(String level) {
		this.level = level;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSelectable() {
		return selectable;
	}

	public void setSelectable(String selectable) {
		this.selectable = selectable;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Layer layer = (Layer) o;
		return Objects.equals(uuid, layer.uuid) && Objects.equals(type, layer.type)
				&& Objects.equals(locked, layer.locked) && Objects.equals(visible, layer.visible)
				&& Objects.equals(level, layer.level) && Objects.equals(name, layer.name)
				&& Objects.equals(selectable, layer.selectable);
	}

	@Override
	public int hashCode() {
		return Objects.hash(uuid, type, locked, visible, level, name, selectable);
	}

}
