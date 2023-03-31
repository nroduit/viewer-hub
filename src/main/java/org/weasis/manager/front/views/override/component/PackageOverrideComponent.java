package org.weasis.manager.front.views.override.component;

import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.weasis.manager.front.components.BoxShadowComponent;

/**
 * Given the result found from the search bar, display a combination of
 * descriptions/textfields in order to override the configuration of the package/launch
 * config/group selected
 */
public class PackageOverrideComponent extends VerticalLayout {

	private PackageOverrideGrid packageOverrideGrid;

	public PackageOverrideComponent() {
		setWidthFull();

		// Grid
		this.packageOverrideGrid = new PackageOverrideGrid();

		// Package Override layout
		HorizontalLayout packageOverrideLayout = new HorizontalLayout();
		packageOverrideLayout.setWidthFull();
		packageOverrideLayout.add(packageOverrideGrid);
		BoxShadowComponent packageOverrideBoxShadowComponent = new BoxShadowComponent(packageOverrideLayout);
		packageOverrideBoxShadowComponent.getElement().getStyle().set("padding", "1%");
		packageOverrideBoxShadowComponent.getElement().getStyle().set("width", "44%");
		packageOverrideBoxShadowComponent.setWidthFull();
		add(packageOverrideBoxShadowComponent);
	}

}
