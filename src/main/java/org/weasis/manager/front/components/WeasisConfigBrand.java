package org.weasis.manager.front.components;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;

import java.io.Serial;

public class WeasisConfigBrand extends Composite<Div> {

	@Serial
	private static final long serialVersionUID = -4354338543637288856L;

	private Div div;

	private Image logo;

	private Span text;

	public WeasisConfigBrand() {
		div = getContent();
		div.getStyle().set("display", "contents");

		logo = new Image("logo/weasis.svg", "logo");
		text = new Span("WeasisConfig");
		div.add(logo, text);
	}

}
