package org.weasis.manager.front.components;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;

public class BoxShadowComponent extends Div {

	public BoxShadowComponent(Component... component) {
		this.getElement().getStyle().set("box-shadow", "var(--lumo-box-shadow-s)");
		this.getElement().getStyle().set("border-radius", "var(--lumo-border-radius-m)");
		this.getElement().getStyle().set("background-color", "hsla(245, 100%, 100%, 0.03)");
		this.add(component);
	}

}
