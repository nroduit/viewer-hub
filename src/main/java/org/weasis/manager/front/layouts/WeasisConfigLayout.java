package org.weasis.manager.front.layouts;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.tabs.Tabs.Orientation;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.RouterLink;
import java.util.HashMap;
import java.util.Map;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.front.components.WeasisConfigBrand;
import org.weasis.manager.front.views.annotations.AnnotationsView;
import org.weasis.manager.front.views.association.AssociationView;
import org.weasis.manager.front.views.preferences.ApplicationPreferencesView;
import org.weasis.manager.front.views.preferences.LaunchPreferencesView;

/**
 * WeasisConfig Layout: use of "AppLayout"
 */
public class WeasisConfigLayout extends AppLayout implements BeforeEnterObserver {

	private static final long serialVersionUID = 1L;

	// UI COMPONENTS
	private WeasisConfigBrand weasisConfigBrand;

	private Tabs menu;

	private Tab applicationPreferencesTab;

	private Tab launchPreferencesTab;

	private Tab annotationsTab;

	private Tab associationTab;

	private Icon swaggerIcon;

	// DATA
	private Map<Class<? extends Component>, Tab> navigationTargetToTab;

	/**
	 * Create layout
	 */
	public WeasisConfigLayout() {
		init();

		// Create components
		createWeasisConfigBrand();
		createMenu();
		createIconSwagger();

		// Add components in layout
		addToNavbar(weasisConfigBrand, menu, swaggerIcon);
	}

	/**
	 * Create the swagger icon and link to the correct url
	 */
	private void createIconSwagger() {
		swaggerIcon = new Icon(VaadinIcon.COMPILE);
		swaggerIcon.getStyle().set("margin-right", "20px");

		// Redirect to spring doc/swagger
		swaggerIcon.getElement().addEventListener("click", e -> {
			ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
			UI.getCurrent().getPage()
					.open(String.format("%s%s",
							ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString(),
							EndPoint.SPRING_DOC_PATH), "_blank");
		});
	}

	private void init() {
		navigationTargetToTab = new HashMap<>();
	}

	private void createWeasisConfigBrand() {
		weasisConfigBrand = new WeasisConfigBrand();
	}

	private void createMenu() {
		menu = new Tabs();
		menu.setWidthFull();
		menu.setOrientation(Orientation.HORIZONTAL);

		createApplicationPreferencesTab();
		createLaunchPreferencesTab();
		createAnnotationsTab();
		createAssociationTab();

		menu.add(applicationPreferencesTab, launchPreferencesTab, annotationsTab, associationTab);
	}

	private void createApplicationPreferencesTab() {
		RouterLink applicationPreferencesLink = new RouterLink("Application Preferences",
				ApplicationPreferencesView.class);
		applicationPreferencesTab = new Tab(applicationPreferencesLink);
		navigationTargetToTab.put(ApplicationPreferencesView.class, applicationPreferencesTab);
	}

	private void createLaunchPreferencesTab() {
		RouterLink launchPreferencesLink = new RouterLink("Launch Preferences", LaunchPreferencesView.class);
		launchPreferencesTab = new Tab(launchPreferencesLink);
		navigationTargetToTab.put(LaunchPreferencesView.class, launchPreferencesTab);
	}

	private void createAnnotationsTab() {
		RouterLink annotationsLink = new RouterLink("Annotations", AnnotationsView.class);
		annotationsTab = new Tab(annotationsLink);
		annotationsTab.setEnabled(false);
		navigationTargetToTab.put(AnnotationsView.class, annotationsTab);
	}

	/**
	 * Create the menu for the view association
	 */
	private void createAssociationTab() {
		RouterLink associationLink = new RouterLink("Association", AssociationView.class);
		associationTab = new Tab(associationLink);
		navigationTargetToTab.put(AssociationView.class, associationTab);
	}

	@Override
	public void beforeEnter(BeforeEnterEvent event) {
		menu.setSelectedTab(navigationTargetToTab.get(event.getNavigationTarget()));
	}

}
