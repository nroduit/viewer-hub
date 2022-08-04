
package org.weasis.manager.front.help;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.weasis.manager.front.layouts.MainLayout;

@Route(value = HelpView.ROUTE, layout = MainLayout.class)
@PageTitle("Weasis Manager - Help")
@Tag("help-view")
@Uses(Icon.class)
public class HelpView extends VerticalLayout {

	public static final String VIEW_NAME = "Help";

	public static final String ROUTE = "help";

	public HelpView() {
		setSizeFull();
		H1 heading = new H1("Help");
		VerticalLayout layout = new VerticalLayout();
		layout.add(heading);
		this.add(layout);
	}

}
