package org.weasis.manager.front.views.preferences.application;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValue.ValueChangeEvent;
import com.vaadin.flow.component.HasValue.ValueChangeListener;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.model.WeasisModule;
import org.weasis.manager.back.model.WeasisProfile;
import org.weasis.manager.front.layouts.MainLayout;
import org.weasis.manager.front.views.AbstractView;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

@Route(value = ApplicationPreferencesView.ROUTE, layout = MainLayout.class)
@RouteAlias(value = "", layout = MainLayout.class)
@Secured({ "ROLE_admin" })
public class ApplicationPreferencesView extends AbstractView implements AfterNavigationObserver {

	@Serial
	private static final long serialVersionUID = -5300666253306864844L;

	public static final String ROUTE = "apppref";

	public static final String VIEW_NAME = "Application preferences";

	// CONTROLLER
	private final ApplicationPreferencesLogic logic;

	// UI COMPONENTS
	private FormLayout queryLayout;

	private ComboBox<TargetEntity> userSelector;

	private ComboBox<WeasisProfile> weasisProfileSelector;

	private ComboBox<WeasisModule> weasisModuleSelector;

	private TextArea preferencesFld;

	// DATA
	private List<TargetEntity> users;

	private ListDataProvider<TargetEntity> usersDataProvider;

	private List<WeasisProfile> weasisProfiles;

	private ListDataProvider<WeasisProfile> weasisProfilesDataProvider;

	private List<WeasisModule> weasisModules;

	private ListDataProvider<WeasisModule> weasisModulesDataProvider;

	private TargetEntity selectedUser;

	private WeasisProfile selectedWeasisProfile;

	private WeasisModule selectedWeasisModule;

	@Autowired
	public ApplicationPreferencesView(ApplicationPreferencesLogic logic) {
		// Bind the autowired service
		this.logic = logic;

		init();
		createView();

		// Set the view created in the service
		this.logic.setView(this);

		createMainLayout();

		add(mainLayout);
	}

	public void displayUsersField(List<TargetEntity> users) {
		this.users.clear();
		this.users.addAll(users);
		usersDataProvider.refreshAll();

		userSelector.setEnabled(true);

		if (users.isEmpty()) {
			userSelector.setPlaceholder("No users found!");
			// userSelector.setReadOnly(true); bug Vaadin -
			// https://github.com/vaadin/vaadin-combo-box-flow/issues/318
		}
		else {
			userSelector.setPlaceholder("Please select or type a User...");
			userSelector.setReadOnly(false);
			userSelector.focus();
		}
	}

	public void displayWeasisProfilesField(List<WeasisProfile> weasisProfiles) {
		this.weasisProfiles.clear();
		this.weasisProfiles.addAll(weasisProfiles);
		weasisProfilesDataProvider.refreshAll();

		weasisProfileSelector.setEnabled(true);

		if (weasisProfiles.isEmpty()) {
			weasisProfileSelector.setPlaceholder("No Weasis Profile found for this user!");
			// weasisProfileSelector.setReadOnly(true); bug Vaadin -
			// https://github.com/vaadin/vaadin-combo-box-flow/issues/318
		}
		else {
			weasisProfileSelector.setPlaceholder("Please select or type a Weasis Profile...");
			weasisProfileSelector.setReadOnly(false);
			weasisProfileSelector.focus();
		}
	}

	public void displayWeasisModulesField(List<WeasisModule> weasisModules) {
		this.weasisModules.clear();
		this.weasisModules.addAll(weasisModules);
		weasisModulesDataProvider.refreshAll();

		weasisModuleSelector.setEnabled(true);

		if (weasisModules.isEmpty()) {
			weasisModuleSelector.setPlaceholder("No Weasis Module found for this user and this Weasis Profile!");
			// weasisModuleSelector.setReadOnly(true); bug Vaadin -
			// https://github.com/vaadin/vaadin-combo-box-flow/issues/318
		}
		else {
			weasisModuleSelector.setPlaceholder("Please select or type a Weasis Module...");
			weasisModuleSelector.setReadOnly(false);
			weasisModuleSelector.focus();
		}
	}

	public void displayPreferencesField(String preferences) {
		preferencesFld.setEnabled(true);

		if (preferences != null && !preferences.isEmpty()) {
			preferencesFld.setValue(preferences);
		}
		else {
			preferencesFld.setValue("No preferences found for this user, Weasis Profile and Weasis Module!");
		}
	}

	@Override
	public void afterNavigation(AfterNavigationEvent event) {
		logic.viewOpened();
	}

	private void init() {
		users = new ArrayList<>();

		usersDataProvider = DataProvider.ofCollection(users);
		usersDataProvider.setSortOrder(TargetEntity::getName, SortDirection.ASCENDING);

		weasisProfiles = new ArrayList<>();

		weasisProfilesDataProvider = DataProvider.ofCollection(weasisProfiles);
		weasisProfilesDataProvider.setSortOrder(WeasisProfile::getName, SortDirection.ASCENDING);

		weasisModules = new ArrayList<>();

		weasisModulesDataProvider = DataProvider.ofCollection(weasisModules);
		weasisModulesDataProvider.setSortOrder(WeasisModule::getName, SortDirection.ASCENDING);
	}

	private void createView() {
		getStyle().set("min-width", "300px");
		setSizeFull();
	}

	private void createMainLayout() {
		mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();

		createQueryLayout();

		mainLayout.add(queryLayout, preferencesFld);
	}

	private void createQueryLayout() {
		queryLayout = new FormLayout();
		queryLayout.setWidth("100%");
		queryLayout.setResponsiveSteps(new ResponsiveStep("0px", 1), new ResponsiveStep("500px", 3));

		createUserSelector();
		createWeasisProfileSelector();
		createWeasisModuleSelector();
		createPreferencesField();

		queryLayout.add(userSelector, weasisProfileSelector, weasisModuleSelector);
	}

	@SuppressWarnings("serial")
	private void createUserSelector() {
		userSelector = new ComboBox<>();
		userSelector.setAllowCustomValue(false);
		userSelector.setLabel("User");
		userSelector.setItemLabelGenerator(TargetEntity::getName);
		userSelector.setClearButtonVisible(true);
		userSelector.setEnabled(false);

		userSelector.setItems(usersDataProvider);

		userSelector.addValueChangeListener(new ValueChangeListener<ValueChangeEvent<TargetEntity>>() {

			@Override
			public void valueChanged(ValueChangeEvent<TargetEntity> event) {
				if (event.getValue() != null) {
					selectedUser = event.getValue();
					logic.userSelection(selectedUser);
				}
				else {
					clearAndDisable(weasisProfileSelector);
					clearAndDisable(weasisModuleSelector);
					clearAndDisable(preferencesFld);

					userSelector.focus();
				}
			}
		});
	}

	@SuppressWarnings("serial")
	private void createWeasisProfileSelector() {
		weasisProfileSelector = new ComboBox<>();
		weasisProfileSelector.setItems(new ArrayList<>());
		weasisProfileSelector.setAllowCustomValue(false);
		weasisProfileSelector.setLabel("Weasis Profile");
		weasisProfileSelector.setItemLabelGenerator(WeasisProfile::getName);
		weasisProfileSelector.setClearButtonVisible(true);
		weasisProfileSelector.setEnabled(false);

		weasisProfileSelector.setItems(weasisProfilesDataProvider);

		weasisProfileSelector.addValueChangeListener(new ValueChangeListener<ValueChangeEvent<WeasisProfile>>() {

			@Override
			public void valueChanged(ValueChangeEvent<WeasisProfile> event) {
				if (event.getValue() != null) {
					selectedWeasisProfile = event.getValue();
					logic.weasisProfileSelection(selectedUser, selectedWeasisProfile);
				}
				else {
					clearAndDisable(weasisModuleSelector);
					clearAndDisable(preferencesFld);

					weasisProfileSelector.focus();
				}
			}

		});
	}

	@SuppressWarnings("serial")
	private void createWeasisModuleSelector() {
		weasisModuleSelector = new ComboBox<>();
		weasisModuleSelector.setItems(new ArrayList<>());
		weasisModuleSelector.setAllowCustomValue(false);
		weasisModuleSelector.setLabel("Weasis Module");
		weasisModuleSelector.setItemLabelGenerator(WeasisModule::getName);
		weasisModuleSelector.setClearButtonVisible(true);
		weasisModuleSelector.setEnabled(false);

		weasisModuleSelector.setItems(weasisModulesDataProvider);

		weasisModuleSelector.addValueChangeListener(new ValueChangeListener<ValueChangeEvent<WeasisModule>>() {

			@Override
			public void valueChanged(ValueChangeEvent<WeasisModule> event) {
				if (event.getValue() != null) {
					selectedWeasisModule = event.getValue();
					logic.weasisModuleSelection(selectedUser, selectedWeasisProfile, selectedWeasisModule);
				}
				else {
					clearAndDisable(preferencesFld);

					weasisModuleSelector.focus();
				}
			}
		});
	}

	private void createPreferencesField() {
		preferencesFld = new TextArea();
		preferencesFld.setSizeFull();
		preferencesFld.setLabel("Preferences");
		// preferencesFld.setReadOnly(true); //
		// https://github.com/vaadin/vaadin-text-field-flow/issues/129
		preferencesFld.setEnabled(false);
		preferencesFld.getStyle().set("overflow-y", "auto");
	}

	private void clearAndDisable(Component component) {
		if (component instanceof ComboBox<?>) {
			((ComboBox<?>) component).clear();
			((ComboBox<?>) component).setItems(new ArrayList<>());
			((ComboBox<?>) component).setEnabled(false);
		}
		else if (component instanceof TextArea) {
			((TextArea) component).clear();
			((TextArea) component).setEnabled(false);
		}
	}

}
