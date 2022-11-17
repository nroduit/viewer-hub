package org.weasis.manager.front.views.weasisconfig.preferences.launch;

import static java.text.MessageFormat.format;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.HasValue.ValueChangeEvent;
import com.vaadin.flow.component.HasValue.ValueChangeListener;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.GeneratedVaadinComboBox.CustomValueSetEvent;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.StatusChangeEvent;
import com.vaadin.flow.data.binder.StatusChangeListener;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.Route;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.model.LaunchPreferencesData;
import org.weasis.manager.back.model.Message;
import org.weasis.manager.back.model.MessageFormat;
import org.weasis.manager.back.model.MessageLevel;
import org.weasis.manager.back.model.MessageType;
import org.weasis.manager.back.model.PreferenceLaunch;
import org.weasis.manager.back.model.WeasisConfig;
import org.weasis.manager.front.layouts.MainLayout;
import org.weasis.manager.front.views.AbstractView;

@Route(value = LaunchPreferencesView.ROUTE, layout = MainLayout.class)
public class LaunchPreferencesView extends AbstractView implements AfterNavigationObserver {

	private static final long serialVersionUID = 1L;

	public static final String ROUTE = "launchpref";

	public static final String VIEW_NAME = "Launch preferences";

	// CONTROLLER
	private final LaunchPreferencesLogic logic;

	// UI COMPONENTS
	private FormLayout queryLayout;

	private Select<TargetType> targetTypeSelector;

	private ComboBox<TargetEntity> targetSelector;

	private ComboBox<WeasisConfig> weasisConfigSelector;

	private Span preferencesLayoutTitle;

	private FormLayout preferencesLayout;

	private ComboBox<PreferenceLaunch> preferenceLaunchSelector;

	private ComboBox<WeasisConfig> preferenceConfigSelector;

	private TextField preferenceVersionFld;

	private HorizontalLayout buttonBar;

	private Button cancelBtn;

	private Button saveBtn;

	// DATA
	private List<TargetEntity> targets;

	private ListDataProvider<TargetEntity> targetsDataProvider;

	private List<WeasisConfig> weasisConfigs;

	private ListDataProvider<WeasisConfig> weasisConfigDataProvider;

	private List<WeasisConfig> allWeasisConfigs;

	private ListDataProvider<WeasisConfig> allWeasisConfigDataProvider;

	private TargetType selectedTargetType;

	private TargetEntity selectedTarget;

	private WeasisConfig selectedWeasisConfig;

	private LaunchPreferencesData launchPreferencesData;

	private Binder<LaunchPreferencesData> binder;

	@Autowired
	public LaunchPreferencesView(LaunchPreferencesLogic logic) {
		// Bind the autowired service
		this.logic = logic;

		init();
		createView();

		// Set the view created in the service
		this.logic.setView(this);

		createMainLayout();
		add(mainLayout);

		bindFields();
	}

	@Override
	public void afterNavigation(AfterNavigationEvent event) {
		logic.viewOpened();
	}

	public void loadTargets(List<TargetEntity> targets) {
		this.targets.clear();
		this.targets.addAll(targets);
		this.targetsDataProvider.refreshAll();
		targetSelector.setEnabled(true);
		targetSelector.setLabel(selectedTargetType.getDescription());

		if (targets.isEmpty()) {
			targetSelector.setPlaceholder(format("No {0} found!", selectedTargetType.getDescription()));
			// preferenceOwnerSelector.setReadOnly(true); bug Vaadin -
			// https://github.com/vaadin/vaadin-combo-box-flow/issues/318
		}
		else {
			targetSelector.setPlaceholder(format("Please select or type {0}...", selectedTargetType.getDescription()));
			targetSelector.setReadOnly(false);
			targetSelector.focus();
		}
	}

	public void loadConfigs(List<WeasisConfig> configs) {
		this.weasisConfigs.clear();
		this.weasisConfigs.addAll(configs);
		this.weasisConfigDataProvider.refreshAll();

		weasisConfigSelector.setEnabled(true);

		if (configs.isEmpty()) {
			weasisConfigSelector.setPlaceholder("No Weasis Config found ");
			// weasisProfilesSelector.setReadOnly(true); bug Vaadin -
			// https://github.com/vaadin/vaadin-combo-box-flow/issues/318
		}
		else {
			weasisConfigSelector.setPlaceholder("Please select or type a Weasis Config...");
			weasisConfigSelector.setReadOnly(false);
			weasisConfigSelector.focus();
		}
	}

	public void loadLaunchPreferences(LaunchPreferencesData launchPreferencesData) {
		this.launchPreferencesData = launchPreferencesData;

		preferenceLaunchSelector.setEnabled(true);
		preferenceConfigSelector.setEnabled(true);
		preferenceVersionFld.setEnabled(true);

		binder.readBean(this.launchPreferencesData);
	}

	public void loadLaunchPreferenceConfigs(List<WeasisConfig> weasisConfigs) {
		this.allWeasisConfigs.clear();
		this.allWeasisConfigs.addAll(weasisConfigs);

		allWeasisConfigDataProvider.refreshAll();
	}

	@SuppressWarnings("serial")
	private void init() {
		targets = new ArrayList<>();

		targetsDataProvider = DataProvider.ofCollection(targets);
		targetsDataProvider.setSortOrder(TargetEntity::getName, SortDirection.ASCENDING);

		weasisConfigs = new ArrayList<>();

		weasisConfigDataProvider = DataProvider.ofCollection(weasisConfigs);
		weasisConfigDataProvider.setSortOrder(WeasisConfig::getName, SortDirection.ASCENDING);

		allWeasisConfigs = new ArrayList<>();

		allWeasisConfigDataProvider = DataProvider.ofCollection(allWeasisConfigs);
		allWeasisConfigDataProvider.setSortOrder(WeasisConfig::getName, SortDirection.ASCENDING);

		binder = new Binder<>(LaunchPreferencesData.class);
		binder.addStatusChangeListener(new StatusChangeListener() {

			@Override
			public void statusChange(StatusChangeEvent event) {
				saveBtn.setEnabled(binder.hasChanges());
			}
		});
	}

	private void createView() {
		getStyle().set("min-width", "300px");
		setSizeFull();
	}

	private void createMainLayout() {
		mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();

		createQueryLayout();
		createPreferencesLayoutTitle();
		createPreferencesLayout();
		createButtonBar();

		mainLayout.add(queryLayout, preferencesLayoutTitle, preferencesLayout, buttonBar);
	}

	private void createQueryLayout() {
		queryLayout = new FormLayout();
		queryLayout.setWidth("100%");
		queryLayout.setResponsiveSteps(new ResponsiveStep("0px", 1), new ResponsiveStep("300px", 3));

		createTargetTypeSelector();
		createTargetSelector();
		createWeasisConfigSelector();

		queryLayout.add(targetTypeSelector, targetSelector, weasisConfigSelector);
	}

	@SuppressWarnings("serial")
	private void createTargetTypeSelector() {
		targetTypeSelector = new Select<>();
		targetTypeSelector.setLabel("Target type");
		targetTypeSelector.setItemLabelGenerator(TargetType::getDescription);
		targetTypeSelector.setAutofocus(true);
		targetTypeSelector.setPlaceholder("Please select a target type...");

		targetTypeSelector.setItems(TargetType.values());

		targetTypeSelector.addValueChangeListener(new ValueChangeListener<ValueChangeEvent<TargetType>>() {

			@Override
			public void valueChanged(ValueChangeEvent<TargetType> event) {

				clearAndDisable(targetSelector);
				clearAndDisable(weasisConfigSelector);
				clearAndDisable(preferenceLaunchSelector);
				clearAndDisable(preferenceConfigSelector);
				clearAndDisable(preferenceVersionFld);

				selectedTargetType = event.getValue();

				logic.targetTypeSelected(selectedTargetType);
			}

		});
	}

	@SuppressWarnings("serial")
	private void createTargetSelector() {
		targetSelector = new ComboBox<>();
		targetSelector.setLabel("Target");
		targetSelector.setItemLabelGenerator(TargetEntity::getName);
		targetSelector.setClearButtonVisible(true);
		targetSelector.setEnabled(false);
		targetSelector.setAllowCustomValue(true);

		targetSelector.setDataProvider(targetsDataProvider);

		targetSelector.addValueChangeListener(new ValueChangeListener<ValueChangeEvent<TargetEntity>>() {

			@Override
			public void valueChanged(ValueChangeEvent<TargetEntity> event) {

				clearAndDisable(weasisConfigSelector);
				clearAndDisable(preferenceLaunchSelector);
				clearAndDisable(preferenceConfigSelector);
				clearAndDisable(preferenceVersionFld);

				selectedTarget = event.getValue();
				if (selectedTarget != null) {
					logic.targetSelected(selectedTarget);
				}
			}
		});

		targetSelector.addCustomValueSetListener(
				(ComponentEventListener<CustomValueSetEvent<ComboBox<TargetEntity>>>) event -> {
					String customValue = event.getDetail();
					TargetEntity targetEntity = new TargetEntity();
					targetEntity.setName(customValue);
					switch (selectedTargetType) {
						case HOST:
							targetEntity.setType(TargetType.HOST);
							break;
						case USER:
							targetEntity.setType(TargetType.USER);
							break;
					}
					targets.add(targetEntity);
					targetsDataProvider.refreshAll();
					targetSelector.setValue(targetEntity);
				});
	}

	@SuppressWarnings("serial")
	private void createWeasisConfigSelector() {
		weasisConfigSelector = new ComboBox<>();
		weasisConfigSelector.setAllowCustomValue(false);
		weasisConfigSelector.setLabel("Extended Config");
		weasisConfigSelector.setItemLabelGenerator(WeasisConfig::getName);
		weasisConfigSelector.setClearButtonVisible(true);
		weasisConfigSelector.setEnabled(false);

		weasisConfigSelector.setDataProvider(weasisConfigDataProvider);

		weasisConfigSelector.addValueChangeListener(new ValueChangeListener<ValueChangeEvent<WeasisConfig>>() {

			@Override
			public void valueChanged(ValueChangeEvent<WeasisConfig> event) {

				clearAndDisable(preferenceLaunchSelector);
				clearAndDisable(preferenceConfigSelector);
				clearAndDisable(preferenceVersionFld);

				selectedWeasisConfig = event.getValue();
				if (selectedWeasisConfig != null) {
					logic.weasisConfigSelected(selectedTarget, selectedWeasisConfig);
				}
			}
		});
	}

	private void createPreferencesLayoutTitle() {
		preferencesLayoutTitle = new Span("Overloads");
		preferencesLayoutTitle.setWidth("100%");
		preferencesLayoutTitle.setEnabled(false);
	}

	private void createPreferencesLayout() {
		preferencesLayout = new FormLayout();
		preferencesLayout.getStyle().set("margin", "0");
		preferencesLayout.getStyle().set("padding", "0px 16px 12px 16px");

		preferencesLayout.setResponsiveSteps(new ResponsiveStep("0px", 1), new ResponsiveStep("300px", 3));

		preferencesLayout.getStyle().set("border", "1px solid gray");

		createPreferenceLaunchSelector();
		createPreferenceConfigSelector();
		createPreferenceVersionFld();

		preferencesLayout.add(preferenceLaunchSelector, preferenceConfigSelector, preferenceVersionFld);
	}

	private void createPreferenceLaunchSelector() {
		preferenceLaunchSelector = new ComboBox<>();
		preferenceLaunchSelector.setLabel("Launch");
		preferenceLaunchSelector.setClearButtonVisible(true);
		preferenceLaunchSelector.setEnabled(false);

		preferenceLaunchSelector.setItems(PreferenceLaunch.values());
	}

	private void createPreferenceConfigSelector() {
		preferenceConfigSelector = new ComboBox<>();
		preferenceConfigSelector.setLabel("Extended Config");
		preferenceConfigSelector.setItemLabelGenerator(WeasisConfig::getName);
		preferenceConfigSelector.setClearButtonVisible(true);
		preferenceConfigSelector.setEnabled(false);

		preferenceConfigSelector.setDataProvider(allWeasisConfigDataProvider);
	}

	private void createPreferenceVersionFld() {
		preferenceVersionFld = new TextField();
		preferenceVersionFld.setLabel("Version");
		preferenceVersionFld.setClearButtonVisible(true);
		preferenceVersionFld.setEnabled(false);
		preferenceVersionFld.setValueChangeMode(ValueChangeMode.EAGER);
	}

	private void createButtonBar() {
		buttonBar = new HorizontalLayout();

		createCancelBtn();
		createSaveBtn();

		buttonBar.add(cancelBtn, saveBtn);
	}

	@SuppressWarnings("serial")
	private void createCancelBtn() {
		cancelBtn = new Button("Cancel");

		cancelBtn.addClickListener(new ComponentEventListener<ClickEvent<Button>>() {

			@Override
			public void onComponentEvent(ClickEvent<Button> event) {
				binder.readBean(launchPreferencesData);
			}
		});
	}

	@SuppressWarnings("serial")
	private void createSaveBtn() {
		saveBtn = new Button("Save");
		saveBtn.setEnabled(false);
		saveBtn.addClickShortcut(Key.ENTER);

		saveBtn.addClickListener(new ComponentEventListener<ClickEvent<Button>>() {

			@Override
			public void onComponentEvent(ClickEvent<Button> event) {
				try {
					LaunchPreferencesData initialLaunchPreferencesData = launchPreferencesData
							.clone(launchPreferencesData);
					binder.writeBean(launchPreferencesData);

					logic.saveLaunchPreferences(initialLaunchPreferencesData, launchPreferencesData);
				}
				catch (ValidationException e) {
					Message message = new Message(MessageLevel.ERROR, MessageFormat.TEXT,
							"Une erreur est survenue lors de la validation des champs");
					displayMessage(message, MessageType.NOTIFICATION_MESSAGE);
				}
			}
		});
	}

	private void bindFields() {
		binder.forField(preferenceLaunchSelector).bind(LaunchPreferencesData::getPreferenceLaunch,
				LaunchPreferencesData::setPreferenceLaunch);

		binder.forField(preferenceConfigSelector).bind(LaunchPreferencesData::getPreferenceConfig,
				LaunchPreferencesData::setPreferenceConfig);

		binder.forField(preferenceVersionFld).bind(LaunchPreferencesData::getPreferenceVersion,
				LaunchPreferencesData::setPreferenceVersion);
	}

	private void clearAndDisable(Component component) {
		if (component instanceof ComboBox<?>) {
			((ComboBox<?>) component).clear();
			((ComboBox<?>) component).setEnabled(false);
		}
		else if (component instanceof TextField) {
			((TextField) component).clear();
			((TextField) component).setEnabled(false);
		}
	}

}
