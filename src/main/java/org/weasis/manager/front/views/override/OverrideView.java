package org.weasis.manager.front.views.override;

import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;
import org.weasis.manager.front.layouts.MainLayout;
import org.weasis.manager.front.views.AbstractView;

/**
 * View managing override of package configuration
 */
@Route(value = OverrideView.ROUTE, layout = MainLayout.class)
public class OverrideView extends AbstractView {

	public static final String ROUTE = "override";

	public static final String VIEW_NAME = "Package configuration";

	// Logic
	private final transient OverrideLogic overrideLogic;

	// Components

	@Autowired
	public OverrideView(OverrideLogic overrideLogic) {
		this.overrideLogic = overrideLogic;
		// Set the view in the service
		this.overrideLogic.setOverrideView(this);

		// Build components
		buildComponents();

		// Add components in the view
		addComponentsView();
	}

	/**
	 * Build components
	 */
	private void buildComponents() {

	}

	/**
	 * Add components in the view
	 */
	private void addComponentsView() {

	}

}
