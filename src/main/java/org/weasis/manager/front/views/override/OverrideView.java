package org.weasis.manager.front.views.override;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.contextmenu.GridContextMenu;
import com.vaadin.flow.component.grid.contextmenu.GridMenuItem;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.data.binder.BinderValidationStatus;
import com.vaadin.flow.dom.DomEventListener;
import com.vaadin.flow.router.Route;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.model.Message;
import org.weasis.manager.back.model.MessageFormat;
import org.weasis.manager.back.model.MessageLevel;
import org.weasis.manager.back.model.MessageType;
import org.weasis.manager.front.layouts.MainLayout;
import org.weasis.manager.front.views.AbstractView;
import org.weasis.manager.front.views.override.component.*;

import java.util.Set;

import static org.weasis.manager.back.constant.PropertiesFileName.I18N_PATTERN_NAME;
import static org.weasis.manager.back.constant.PropertiesFileName.PACKAGE_PATTERN_NAME;

/**
 * View managing override of package configuration
 */
@Route(value = OverrideView.ROUTE, layout = MainLayout.class)
public class OverrideView extends AbstractView {

	public static final String ROUTE = "override";

	public static final String VIEW_NAME = "Package";

	// Logic
	private final transient OverrideLogic overrideLogic;

	// UI components
	private Button refreshGridButton;

	private Button createNewGroupConfigButton;

	private PackageOverrideGrid packageOverrideGrid;

	private final OverrideDataProvider<OverrideConfigEntity> overrideDataProvider;

	private PackageVersionUpload packageVersionUpload;

	// private UI ui;

	@Autowired
	public OverrideView(final OverrideLogic overrideLogic,
			final OverrideDataProvider<OverrideConfigEntity> overrideDataProvider) {
		this.overrideLogic = overrideLogic;
		this.overrideDataProvider = overrideDataProvider;

		// Set the view in the service
		this.overrideLogic.setOverrideView(this);

		// Build components
		buildComponents();

		// Add components in the view
		addComponentsView();

		// Add events listeners
		addEventListeners();
	}

	/**
	 * Event listeners:</br>
	 * - textfields displayed in the different tabs of the grid items details: when focus
	 * is not anymore on the texField, update the value of the textField in database
	 */
	private void addEventListeners() {
		// TexFields in the grid
		textFieldsPackageOverrideGridEventsListener();
		// Upload package version
		uploadPackageVersionListener();
	}

	/**
	 * Handle upload of translation i18n and weasis-native package version
	 */
	private void uploadPackageVersionListener() {
		PackageVersionFileUpload packageVersionFileUpload = packageVersionUpload.getPackageVersionFileUpload();
		// Manage the upload of the version (i18n+package) to add
		packageVersionFileUpload.addSucceededListener(event -> {
			if (event.getFileName() != null) {
				if (event.getFileName().contains(I18N_PATTERN_NAME)) {
					overrideLogic.handleI18nVersionToUpload(packageVersionFileUpload.getMemoryBuffer().getInputStream(),
							event.getFileName());
				}
				else if (event.getFileName().contains(PACKAGE_PATTERN_NAME)) {
					String packageVersion = packageVersionUpload.getPackageVersionToUploadTextField().getValue();
					if (packageVersion != null && !packageVersion.isBlank() && packageVersion
						.matches("^(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)(?:-([A-Za-z0-9-]+))?$")) {
						overrideLogic.handlePackageVersionToUpload(
								packageVersionFileUpload.getMemoryBuffer().getInputStream(),
								packageVersionUpload.getPackageVersionToUploadTextField().getValue());
					}
					else {
						packageVersionUpload.getPackageVersionToUploadTextField().setInvalid(true);
						packageVersionUpload.getPackageVersionToUploadTextField()
							.setErrorMessage(
									"Version should match pattern xxx.xxx.xxx with an optional qualifier (-QUALIFIER)");
						packageVersionUpload.getPackageVersionFileUpload().clearFileList();
						displayMessage(
								new Message(MessageLevel.ERROR, MessageFormat.TEXT,
										"Please fill the version before importing a new package"),
								MessageType.NOTIFICATION_MESSAGE);
					}
				}
			}
		});
	}

	/**
	 * Textfields displayed in the different tabs of the grid items details: when focus *
	 * is not anymore on the texfield, update the value of the textfield in database
	 */
	private void textFieldsPackageOverrideGridEventsListener() {
		packageOverrideGrid.getOverrideConfigGridItemDetail()
			.getAllTextFieldsFromGridItemsDetails()
			.forEach(textField -> textField.addBlurListener(e -> {
				OverrideConfigGridItemDetail overrideConfigGridItemDetail = null;

			// @formatter:off
				if(textField.getParent().isPresent()
						&& textField.getParent().get().getParent().isPresent()
						&& textField.getParent().get().getParent().get().getParent().isPresent()){
					// Retrieve the item detail corresponding to the textField
					overrideConfigGridItemDetail = (OverrideConfigGridItemDetail) textField.getParent().get()
							.getParent().get().getParent().get();
				}
				// @formatter:on

				if (overrideConfigGridItemDetail != null && overrideConfigGridItemDetail.getBinder() != null
						&& overrideConfigGridItemDetail.getBinder().getBean() != null) {
					// Update in DB the override config
					overrideLogic.updateOverrideConfig(overrideConfigGridItemDetail.getBinder().getBean());
				}

				// Set back the textfield in read only
				textField.setReadOnly(true);
			}));
	}

	/**
	 * Build components
	 */
	private void buildComponents() {
		// Upload component
		packageVersionUpload = new PackageVersionUpload();

		// Grid + data provider + right click context menu
		packageOverrideGrid = new PackageOverrideGrid(overrideDataProvider);
		overrideDataProvider.setFilter(packageOverrideGrid.getOverrideConfigFilter());
		packageOverrideGrid.setDataProvider(overrideDataProvider);
		createPackageOverrideGridContextMenu();

		// Refresh button
		refreshGridButton = new Button("Refresh", new Icon(VaadinIcon.REFRESH));
		refreshGridButton.addClickListener(buttonClickEvent -> overrideDataProvider.refreshAll());
		refreshGridButton.setMinWidth("47%");

		// Create new group config
		createNewGroupConfigButton = new Button("Create new group config", new Icon(VaadinIcon.PLUS));
		createNewGroupConfigButton.addClickListener(buttonClickEvent -> addNewGroupConfigListener());
		createNewGroupConfigButton.setMinWidth("47%");
	}

	/**
	 * Handle right click event on the grid
	 */
	private void createPackageOverrideGridContextMenu() {
		GridContextMenu<OverrideConfigEntity> ctxMenu = packageOverrideGrid.addContextMenu();
		packageOverrideGrid.getElement()
			.addEventListener("vaadin-context-menu-before-open", packageOverrideGridContextMenuEventListener(ctxMenu));
	}

	/**
	 * Right click on the grid
	 * @param ctxMenu Context menu
	 * @return DomEventListener
	 */
	@NotNull
	private DomEventListener packageOverrideGridContextMenuEventListener(
			GridContextMenu<OverrideConfigEntity> ctxMenu) {
		return e -> {
			Set<OverrideConfigEntity> items = packageOverrideGrid.getSelectedItems();
			ctxMenu.removeAll();
			if (items.isEmpty()) {
				ctxMenu.addItem("Please select a version in the grid");
			}
			else {
				// Dynamically populate the ctx menu
				buildDeleteItemContextMenu(ctxMenu, items);
			}
		};
	}

	/**
	 * Delete context menu
	 * @param ctxMenu context menu
	 * @param items Items
	 */
	private void buildDeleteItemContextMenu(GridContextMenu<OverrideConfigEntity> ctxMenu,
			Set<OverrideConfigEntity> items) {
		for (OverrideConfigEntity o : items) {
			String itemSelected = "%s%s/%s/%s".formatted(o.getPackageVersion().getVersionNumber(),
					o.getPackageVersion().getQualifier() == null ? "" : o.getPackageVersion().getQualifier(),
					o.getLaunchConfig().getName(), o.getTarget().getName());
			GridMenuItem<OverrideConfigEntity> deleteContextMenuItem = ctxMenu
				.addItem("Delete %s ?".formatted(itemSelected));
			deleteContextMenuItem.addComponentAsFirst(VaadinIcon.TRASH.create());
			deleteContextMenuItem.addMenuItemClickListener(ev -> ev.getItem().ifPresent(ov -> {
				try {
					// Delete version in volume
					overrideLogic.deleteVersion(ov);
					// Refresh grid
					overrideDataProvider.refreshAll();
					// Display message
					displayMessage(
							new Message(MessageLevel.INFO, MessageFormat.TEXT, "%s deleted".formatted(itemSelected)),
							MessageType.NOTIFICATION_MESSAGE);
				}
				catch (Exception e) {
					displayMessage(new Message(MessageLevel.ERROR, MessageFormat.TEXT,
							"%s not deleted".formatted(itemSelected)), MessageType.NOTIFICATION_MESSAGE);
				}
			}));
		}
	}

	/**
	 * Create and display a dialog to add a new group config
	 */
	private void addNewGroupConfigListener() {
		// Create and open dialog
		AddGroupConfigDialog addGroupConfigDialog = new AddGroupConfigDialog();
		addGroupConfigDialog.getPackageVersionComboBox().setItems(overrideLogic.retrievePackageVersions());
		addGroupConfigDialog.getLaunchConfigComboBox().setItems(overrideLogic.retrieveLaunchConfigs());
		addGroupConfigDialog.getGroupComboBox().setItems(overrideLogic.retrieveGroups());

		addGroupConfigDialog.open();

		// Listener on create button
		addGroupConfigDialog.getCreateButton().addClickListener(buttonClickEvent -> {
			// Validate inputs
			BinderValidationStatus<OverrideConfigEntity> validate = addGroupConfigDialog.getBinder().validate();

			if (validate.isOk()) {
				// Retrieve target to create
				OverrideConfigEntity overrideConfigToCreate = addGroupConfigDialog.getBinder().getBean();

				// Retrieve the values of the launch config from the default group and
				// copy them in the entity to create
				overrideLogic.copyAllValuesFromDefaultGroupExceptId(overrideConfigToCreate);

				// Create target
				OverrideConfigEntity overrideConfigCreated = overrideLogic.doesOverrideConfigAlreadyExists(
						overrideConfigToCreate) ? null : overrideLogic.updateOverrideConfig(overrideConfigToCreate);

				if (overrideConfigCreated != null) {
					// OverrideConfig has been created
					displayMessage(
							new Message(MessageLevel.INFO, MessageFormat.TEXT,
									String.format("Override config %s has been created", overrideConfigCreated)),
							MessageType.NOTIFICATION_MESSAGE);
					packageOverrideGrid.getOverrideDataProvider().refreshAll();
					addGroupConfigDialog.close();
				}
				else {
					// Override config has not been created because already existing
					displayMessage(
							new Message(MessageLevel.WARN, MessageFormat.TEXT, String
								.format("Override config %s already existing!", overrideConfigToCreate.toString())),
							MessageType.NOTIFICATION_MESSAGE);
				}
			}
		});
	}

	/**
	 * Add components in the view
	 */
	private void addComponentsView() {
		// Upload
		add(packageVersionUpload);
		// Grid
		add(packageOverrideGrid);
		// Buttons
		HorizontalLayout buttonLayout = new HorizontalLayout(refreshGridButton, createNewGroupConfigButton);
		buttonLayout.setWidthFull();

		add(buttonLayout);
		setSizeFull();
		setWidthFull();
	}

	// @Override
	// protected void onAttach(AttachEvent attachEvent) {
	// super.onAttach(attachEvent);
	// ui = attachEvent.getUI();
	// }

	// TODO: refresh not working
	public void clearUploadedFileAndRefresh() {
		// ui.access(() -> {
		// TODO refresh and clear list not working if user doesn't click on refresh button
		// or click to remove uploaded file:
		packageVersionUpload.getPackageVersionFileUpload().clearFileList();
		packageVersionUpload.getPackageVersionToUploadTextField().clear();
		// http://jira.hcuge.ch/projects/WEASISMGR/issues/WEASISMGR-35
		packageOverrideGrid.getOverrideDataProvider().refreshAll();
		// ui.getPage().reload();
		//// ui.navigate(OverrideView.class);
		// });
	}

}
