/*
 *  Copyright (c) 2022-2026 Weasis Team and other contributors.
 *
 *  This program and the accompanying materials are made available under the terms of the Eclipse
 *  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 *  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.viewer.hub.front.views.weasis.preference.application;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.vaadin.lineawesome.LineAwesomeIconUrl;
import org.viewer.hub.front.views.AbstractView;
import org.viewer.hub.front.views.weasis.preference.application.component.NameEntry;
import org.viewer.hub.front.views.weasis.preference.application.component.NameEntryActions;
import org.viewer.hub.front.views.weasis.preference.application.component.NameEntryGridCard;
import org.viewer.hub.front.views.weasis.preference.application.component.PreferencesEmptyState;

import java.io.Serial;
import java.util.List;

@PageTitle(ApplicationPreferencesView.VIEW_NAME)
@Route(AbstractView.WEASIS + ApplicationPreferencesView.ROUTE)
@Menu(order = 0, icon = LineAwesomeIconUrl.CHART_BAR_SOLID)
@Secured({ "ROLE_admin" })
public class ApplicationPreferencesView extends AbstractView implements AfterNavigationObserver {

	@Serial
	private static final long serialVersionUID = -5300666253306864844L;

	public static final String ROUTE = "/apppref";

	public static final String VIEW_NAME = "Preference";

	// CONTROLLER
	private final ApplicationPreferencesLogic logic;

	// UI COMPONENTS
	private NameEntryGridCard targetCard;

	private NameEntryGridCard profileCard;

	private NameEntryGridCard moduleCard;

	private TextArea preferencesFld;

	private PreferencesEmptyState emptyState;

	@Autowired
	public ApplicationPreferencesView(ApplicationPreferencesLogic logic) {
		this.logic = logic;

		this.getStyle().set("min-width", "300px");
		this.setSizeFull();

		// Set the view created in the service
		this.logic.setView(this);

		this.createMainLayout();

		this.add(this.mainLayout);
	}

	@Override
	public void afterNavigation(AfterNavigationEvent event) {
		this.targetCard.reload();
		this.profileCard.reload();
		this.moduleCard.reload();
	}

	/**
	 * Display the preferences of the selected triplet target/profile/module, clear the
	 * preferences if the triplet is incomplete or has no preferences
	 */
	private void refreshPreferences() {
		NameEntry target = this.targetCard.getSelected();
		NameEntry profile = this.profileCard.getSelected();
		NameEntry module = this.moduleCard.getSelected();

		this.preferencesFld.clear();
		String preferences = null;
		if (target != null && profile != null && module != null) {
			preferences = this.logic.loadPreferences(target.getName(), profile.getName(), module.getName());
		}

		boolean hasPreferences = preferences != null && !preferences.isBlank();
		if (hasPreferences) {
			this.preferencesFld.setValue(preferences);
		}
		else {
			this.emptyState.update(target == null ? null : target.getName(), profile == null ? null : profile.getName(),
					module == null ? null : module.getName());
		}
		this.preferencesFld.setVisible(hasPreferences);
		this.emptyState.setVisible(!hasPreferences);
	}

	private void createMainLayout() {
		this.mainLayout = new VerticalLayout();
		this.mainLayout.setSizeFull();

		this.preferencesFld = new TextArea();
		this.preferencesFld.setSizeFull();
		this.preferencesFld.setReadOnly(true);
		this.preferencesFld.setVisible(false);
		this.preferencesFld.getStyle().set("overflow-y", "auto");

		this.emptyState = new PreferencesEmptyState();

		Span preferencesLabel = new Span("Preferences");
		preferencesLabel.getStyle().set("font-weight", "600").set("font-size", "14px");

		VerticalLayout preferencesSection = new VerticalLayout(preferencesLabel, this.preferencesFld, this.emptyState);
		preferencesSection.setPadding(false);
		preferencesSection.setSpacing(false);
		preferencesSection.getStyle().set("gap", "6px");
		preferencesSection.setWidthFull();
		preferencesSection.setFlexGrow(1, this.preferencesFld, this.emptyState);

		this.mainLayout.add(this.createTablesLayout(), preferencesSection);
		this.mainLayout.setFlexGrow(1, preferencesSection);
	}

	@SuppressWarnings("serial")
	private HorizontalLayout createTablesLayout() {
		this.targetCard = new NameEntryGridCard("Users", "User", new NameEntryActions() {

			@Override
			public List<NameEntry> load() {
				return ApplicationPreferencesView.this.logic.loadTargets();
			}

			@Override
			public void select(NameEntry entry) {
				ApplicationPreferencesView.this.refreshPreferences();
			}
		}, false);

		this.profileCard = new NameEntryGridCard("Weasis Profiles", "Profile", new NameEntryActions() {

			@Override
			public List<NameEntry> load() {
				return ApplicationPreferencesView.this.logic.loadProfiles();
			}

			@Override
			public void select(NameEntry entry) {
				ApplicationPreferencesView.this.refreshPreferences();
			}

			@Override
			public boolean save(NameEntry entry, String name) {
				return ApplicationPreferencesView.this.logic.saveProfile(entry, name);
			}

			@Override
			public boolean delete(NameEntry entry) {
				return ApplicationPreferencesView.this.logic.deleteProfile(entry);
			}

			@Override
			public long countPreferences(NameEntry entry) {
				return ApplicationPreferencesView.this.logic.countProfilePreferences(entry);
			}

			@Override
			public boolean isNameAlreadyUsed(String name, Long excludedId) {
				return ApplicationPreferencesView.this.logic.isProfileNameAlreadyUsed(name, excludedId);
			}
		}, true);

		this.moduleCard = new NameEntryGridCard("Weasis Modules", "Module", new NameEntryActions() {

			@Override
			public List<NameEntry> load() {
				return ApplicationPreferencesView.this.logic.loadModules();
			}

			@Override
			public void select(NameEntry entry) {
				ApplicationPreferencesView.this.refreshPreferences();
			}

			@Override
			public boolean save(NameEntry entry, String name) {
				return ApplicationPreferencesView.this.logic.saveModule(entry, name);
			}

			@Override
			public boolean delete(NameEntry entry) {
				return ApplicationPreferencesView.this.logic.deleteModule(entry);
			}

			@Override
			public long countPreferences(NameEntry entry) {
				return ApplicationPreferencesView.this.logic.countModulePreferences(entry);
			}

			@Override
			public boolean isNameAlreadyUsed(String name, Long excludedId) {
				return ApplicationPreferencesView.this.logic.isModuleNameAlreadyUsed(name, excludedId);
			}
		}, true);

		HorizontalLayout tablesLayout = new HorizontalLayout(this.targetCard, this.profileCard, this.moduleCard);
		tablesLayout.setWidthFull();
		tablesLayout.getStyle().set("flex-shrink", "0");
		tablesLayout.setFlexGrow(1, this.targetCard, this.profileCard, this.moduleCard);
		this.targetCard.setWidth("0");
		this.profileCard.setWidth("0");
		this.moduleCard.setWidth("0");
		return tablesLayout;
	}

}
