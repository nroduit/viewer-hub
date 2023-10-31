package org.weasis.manager.front.layouts;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dependency.NpmPackage;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLayout;
import org.springframework.security.access.annotation.Secured;
import org.weasis.manager.back.util.SecurityUtil;
import org.weasis.manager.front.components.Menu;
import org.weasis.manager.front.help.HelpView;
import org.weasis.manager.front.views.association.AssociationView;
import org.weasis.manager.front.views.i18n.I18nView;
import org.weasis.manager.front.views.override.OverrideView;
import org.weasis.manager.front.views.preferences.application.ApplicationPreferencesView;
import org.weasis.manager.front.views.preferences.launch.LaunchPreferencesView;

/** The main layout. Contains the navigation menu. */
@NpmPackage(value = "@polymer/iron-icons", version = "3.0.1")
@JsModule("@polymer/iron-icons/iron-icons.js")
@JsModule("@vaadin/vaadin-lumo-styles/badge.js")
@CssImport(value = "./styles/shared-styles.css")
@CssImport(value = "./styles/empty.css", include = "lumo-badge")
@Route(value = "mainLayout")
@SuppressWarnings("serial")
@Uses(Icon.class)
@Secured({ "ROLE_admin" })
public class MainLayout extends FlexLayout implements RouterLayout {

	private final Menu menu;

	public MainLayout() {
		setSizeFull();
		setClassName("main-layout");

		menu = new Menu();

		// Add secured Menu
		addSecuredMenu(ApplicationPreferencesView.class, ApplicationPreferencesView.VIEW_NAME,
				new Icon(VaadinIcon.CHART_GRID));
		addSecuredMenu(LaunchPreferencesView.class, LaunchPreferencesView.VIEW_NAME, new Icon(VaadinIcon.ROCKET));
		addSecuredMenu(AssociationView.class, AssociationView.VIEW_NAME, new Icon(VaadinIcon.LINK));
		addSecuredMenu(OverrideView.class, OverrideView.VIEW_NAME, new Icon(VaadinIcon.PACKAGE));
		addSecuredMenu(I18nView.class, I18nView.VIEW_NAME, new Icon(VaadinIcon.GLOBE));
		addSecuredMenu(HelpView.class, HelpView.VIEW_NAME, new Icon(VaadinIcon.INFO_CIRCLE));

		// Add menu to the layout
		add(menu);
	}

	/**
	 * Build and add secured menus
	 * @param securedClass View to secure
	 * @param viewName Name of the view
	 * @param icon Icon to apply to the menu
	 */
	private void addSecuredMenu(Class<? extends Component> securedClass, String viewName, Icon icon) {
		if (SecurityUtil.isAccessGranted(securedClass)) {
			menu.addView(securedClass, viewName, icon);
		}
	}

}
