package org.weasis.manager.front.views.annotations;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import org.weasis.manager.front.layouts.WeasisConfigLayout;

@Route(value = "annotations", layout = WeasisConfigLayout.class)
public class AnnotationsView extends Div {

	private static final long serialVersionUID = 1L;

	// UI COMPONENTS
	private final VerticalLayout mainLayout;

	public AnnotationsView() {
		setSizeFull();

		mainLayout = new VerticalLayout();

		Span title = new Span("Annotations");
		title.setWidth("100%");

		Span info = new Span("Not Implemented!");
		info.getStyle().set("color", "red");
		info.setSizeFull();

		mainLayout.add(title, info);

		add(mainLayout);
	}

}
