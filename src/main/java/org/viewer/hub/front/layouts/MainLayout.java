/*
 *  Copyright (c) 2022-2025 Weasis Team and other contributors.
 *
 *  This program and the accompanying materials are made available under the terms of the Eclipse
 *  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 *  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.viewer.hub.front.layouts;

import com.vaadin.componentfactory.ToggleButton;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dependency.NpmPackage;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.vaadin.lineawesome.LineAwesomeIcon;
import org.viewer.hub.back.constant.EndPoint;
import org.viewer.hub.back.util.SecurityUtil;
import org.viewer.hub.front.components.ToggleButtonTheme;

import java.util.List;

/** The main layout. Contains the navigation menu. */
@NpmPackage(value = "@polymer/iron-icons", version = "3.0.1")
@JsModule("@polymer/iron-icons/iron-icons.js")
@JsModule("@vaadin/vaadin-lumo-styles/badge.js")
@CssImport(value = "./styles/shared-styles.css")
@CssImport(value = "./styles/empty.css", include = "lumo-badge")
// @Route(value = "mainLayout")
// @SuppressWarnings("serial")
@Uses(Icon.class)
@Uses(ToggleButton.class)
// @Secured({ "ROLE_admin" })
@Layout
@AnonymousAllowed
// public class MainLayout extends FlexLayout implements RouterLayout {
@UIScope
public class MainLayout extends AppLayout {

	private static final Logger log = LoggerFactory.getLogger(MainLayout.class);

	// private final Menu menu;

	private H1 viewTitle;

	public MainLayout() {
		// this.setSizeFull();
		// this.setClassName("main-layout");

		// this.menu = new Menu();

		setPrimarySection(Section.DRAWER);
		addDrawerContent();
		addHeaderContent();

		// Add secured Menu
		// this.addSecuredMenu(ApplicationPreferencesView.class,
		// ApplicationPreferencesView.VIEW_NAME,
		// new Icon(VaadinIcon.CHART_GRID));
		// this.addSecuredMenu(AssociationView.class, AssociationView.VIEW_NAME, new
		// Icon(VaadinIcon.LINK));
		// this.addSecuredMenu(OverrideView.class, OverrideView.VIEW_NAME, new
		// Icon(VaadinIcon.PACKAGE));
		// this.addSecuredMenu(I18nView.class, I18nView.VIEW_NAME, new
		// Icon(VaadinIcon.GLOBE));
		// this.addSecuredMenu(HelpView.class, HelpView.VIEW_NAME, new
		// Icon(VaadinIcon.INFO_CIRCLE));

		// Add menu to the layout
		// this.add(this.menu);
	}

	private void addHeaderContent() {
		DrawerToggle toggle = new DrawerToggle();
		toggle.setAriaLabel("Menu toggle");

		viewTitle = new H1();
		viewTitle.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.NONE);

		addToNavbar(true, toggle, viewTitle);
	}

	private void addDrawerContent() {
		Span appName = new Span("Viewer-Hub");
		appName.addClassNames(LumoUtility.FontWeight.SEMIBOLD, LumoUtility.FontSize.LARGE);
		Header header = new Header(appName);

		Scroller scroller = new Scroller(createNavigation());

		addToDrawer(header, scroller, createFooter());
	}

	private SideNav createNavigation() {
		SideNav nav = new SideNav();

		// SideNav for Weasis
		SideNavItem weasisLink = new SideNavItem("Weasis");
		// weasisLink.setPrefixComponent(new Image("logo/weasis.svg", "Weasis"));

		// Menu for Weasis: not filtered yet by application
		List<MenuEntry> menuEntries = MenuConfiguration.getMenuEntries();
		menuEntries.forEach(entry -> {
			if (entry.menuClass() != null && SecurityUtil.isAccessGranted(entry.menuClass())) {
				if (entry.icon() != null) {
					weasisLink.addItem(new SideNavItem(entry.title(), entry.path(), new SvgIcon(entry.icon())));
				}
				else {
					weasisLink.addItem(new SideNavItem(entry.title(), entry.path()));
				}
			}
		});

		nav.addItem(weasisLink);

		return nav;
	}

	private Footer createFooter() {
		Footer layout = new Footer();

		// Optional<User> maybeUser = authenticatedUser.get();
		// if (maybeUser.isPresent()) {
		// User user = maybeUser.get();
		//
		// Avatar avatar = new Avatar(user.getName());
		// StreamResource resource = new StreamResource("profile-pic",
		// () -> new ByteArrayInputStream(user.getProfilePicture()));
		// avatar.setImageResource(resource);
		// avatar.setThemeName("xsmall");
		// avatar.getElement().setAttribute("tabindex", "-1");
		//
		// MenuBar userMenu = new MenuBar();
		// userMenu.setThemeName("tertiary-inline contrast");
		//
		// MenuItem userName = userMenu.addItem("");
		// Div div = new Div();
		// div.add(avatar);
		// div.add(user.getName());
		// div.add(new Icon("lumo", "dropdown"));
		// div.addClassNames(LumoUtility.Display.FLEX, LumoUtility.AlignItems.CENTER,
		// LumoUtility.Gap.SMALL);
		// userName.add(div);
		// userName.getSubMenu().addItem("Sign out", e -> {
		// authenticatedUser.logout();
		// });
		//
		// layout.add(userMenu);
		// } else {
		// Anchor loginLink = new Anchor("login", "Sign in");
		// layout.add(loginLink);
		// }

		// ToggleButtonTheme toggleButtonTheme = new ToggleButtonTheme();
		// VerticalLayout themeLayout = new VerticalLayout(toggleButtonTheme,
		// createIconSwagger());
		// themeLayout.getElement().getStyle().set("align-items", "center");
		// layout.add(themeLayout);

		// layout.add(createIconSwagger());
		// layout.add(new ToggleButtonTheme());

		// logout menu item
		// Button logoutButton = new Button("Logout", VaadinIcon.SIGN_OUT.create());
		Button logoutButton = new Button("Logout", LineAwesomeIcon.SIGN_OUT_ALT_SOLID.create());
		logoutButton.addClickListener(event -> SecurityUtil.signOut());
		logoutButton.setSizeFull();
		logoutButton.addThemeVariants(ButtonVariant.MATERIAL_CONTAINED);
		// logoutButton.setThemeName("tertiary-inline contrast");

		// MenuBar userMenu = new MenuBar();
		// userMenu.setThemeName("tertiary-inline contrast");
		//
		// MenuItem userName = userMenu.addItem("Logout");
		// Div div = new Div();
		//
		// div.add(logoutButton);
		//// div.add(new Icon("lumo", "dropdown"));
		// div.addClassNames(LumoUtility.Display.FLEX, LumoUtility.AlignItems.CENTER,
		// LumoUtility.Gap.SMALL);
		// userName.add(div);
		// userName.getSubMenu().addItem("Sign out", e -> {
		//
		// });

		// layout.add(userMenu);

		VerticalLayout themeLayout = new VerticalLayout(/* createIconSwagger(), */ new ToggleButtonTheme(),
				logoutButton);
		themeLayout.getElement().getStyle().set("align-items", "center");
		// layout.add(logoutButton);
		layout.add(themeLayout);

		return layout;
	}

	/**
	 * Create the swagger icon and link to the correct url
	 */
	private Icon createIconSwagger() {
		Icon swaggerIcon = new Icon(VaadinIcon.COMPILE);
		swaggerIcon.getStyle().set("margin-right", "20px");

		// Redirect to spring doc/swagger
		swaggerIcon.getElement().addEventListener("click", e -> {
			ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
			UI.getCurrent()
				.getPage()
				.open(String.format("%s%s", ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString(),
						EndPoint.SPRING_DOC_PATH), "_blank");
		});

		return swaggerIcon;
	}

	@Override
	protected void afterNavigation() {
		super.afterNavigation();
		viewTitle.setText(getCurrentPageTitle());
	}

	private String getCurrentPageTitle() {
		return MenuConfiguration.getPageHeader(getContent()).orElse("");
	}

	// public MainLayout(AuthenticatedUser authenticatedUser, AccessAnnotationChecker
	// accessChecker) {
	// this.authenticatedUser = authenticatedUser;
	// this.accessChecker = accessChecker;
	//
	// setPrimarySection(Section.DRAWER);
	// addDrawerContent();
	// addHeaderContent();
	// }

	// /**
	// * Build and add secured menus
	// * @param securedClass View to secure
	// * @param viewName Name of the view
	// * @param icon Icon to apply to the menu
	// */
	// private void addSecuredMenu(Class<? extends Component> securedClass, String
	// viewName, Icon icon) {
	// if (SecurityUtil.isAccessGranted(securedClass)) {
	// this.menu.addView(securedClass, viewName, icon);
	// }
	// }

}
