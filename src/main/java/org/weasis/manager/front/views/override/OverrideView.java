package org.weasis.manager.front.views.override;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;
import org.weasis.manager.front.layouts.MainLayout;
import org.weasis.manager.front.views.AbstractView;
import org.weasis.manager.front.views.override.component.PackageOverrideComponent;
import org.weasis.manager.front.views.override.component.PackageSelectionComponent;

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
	PackageSelectionComponent packageSelectionComponent;

	PackageOverrideComponent packageOverrideComponent;

	// Layout
	private VerticalLayout overrideLayout;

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
		packageSelectionComponent = new PackageSelectionComponent();
		packageSelectionComponent.getPackageVersionComboBox().setItems(overrideLogic.retrievePackageVersions());
		packageSelectionComponent.getLaunchConfigComboBox().setItems(overrideLogic.retrieveLaunchConfigs());
		packageSelectionComponent.getTargetComboBox().setItems(overrideLogic.retrieveGroups());

		packageOverrideComponent = new PackageOverrideComponent();
	}

	/**
	 * Add components in the view
	 */
	private void addComponentsView() {
		setSizeFull();

		// Layout
		overrideLayout = new VerticalLayout();
		overrideLayout.setWidthFull();
		overrideLayout.setSizeFull();

		// Input
		overrideLayout.add(packageSelectionComponent, packageOverrideComponent);

		// Layout
		add(overrideLayout);
	}

}
