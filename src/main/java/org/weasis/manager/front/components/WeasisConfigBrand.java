package org.weasis.manager.front.components;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;

public class WeasisConfigBrand extends Composite<Div> {

	private static final long serialVersionUID = 1L;

	private Div div;

	private Image logo;

	private Span text;

	public WeasisConfigBrand() {
		div = getContent();
		div.getStyle().set("display", "contents");

		logo = new Image("logo/weasis.svg", "logo");
		text = new Span("WeasisConfig");
		div.add(logo, text);
		div.setMaxHeight("5%");
	}

}
