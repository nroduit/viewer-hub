package org.weasis.manager.front.views.override;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.data.binder.BinderValidationStatus;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.model.Message;
import org.weasis.manager.back.model.MessageFormat;
import org.weasis.manager.back.model.MessageLevel;
import org.weasis.manager.back.model.MessageType;
import org.weasis.manager.front.layouts.MainLayout;
import org.weasis.manager.front.views.AbstractView;
import org.weasis.manager.front.views.override.component.AddGroupConfigDialog;
import org.weasis.manager.front.views.override.component.OverrideConfigGridItemDetail;
import org.weasis.manager.front.views.override.component.PackageOverrideGrid;

/**
 * View managing override of package configuration
 */
@Route(value = OverrideView.ROUTE, layout = MainLayout.class)
public class OverrideView extends AbstractView {

	public static final String ROUTE = "override";

	public static final String VIEW_NAME = "Package configuration";

	// Logic
	private final transient OverrideLogic overrideLogic;

	// UI components
	private Button refreshGridButton;

	private Button createNewGroupConfigButton;

	private PackageOverrideGrid packageOverrideGrid;

	private final OverrideDataProvider<OverrideConfigEntity> overrideDataProvider;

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
	 * is not anymore on the texfield, update the value of the textfield in database
	 */
	private void addEventListeners() {
		packageOverrideGrid.getOverrideConfigGridItemDetail()
			.getAllTextFieldsFromGridItemsDetails()
			.forEach(textField -> textField.addBlurListener(e -> {
				OverrideConfigGridItemDetail overrideConfigGridItemDetail = null;

			// @formatter:off
				if(textField.getParent().isPresent()
						&& textField.getParent().get().getParent().isPresent()
						&& textField.getParent().get().getParent().get().getParent().isPresent()){
					// Rretrive the item detail corresponding to the textfield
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
		// Paginated Grid + data provider
		packageOverrideGrid = new PackageOverrideGrid(overrideDataProvider);
		overrideDataProvider.setFilter(packageOverrideGrid.getOverrideConfigFilter());
		packageOverrideGrid.setDataProvider(overrideDataProvider);

		// Refresh button
		refreshGridButton = new Button("Refresh", new Icon(VaadinIcon.REFRESH));
		refreshGridButton.addClickListener(buttonClickEvent -> overrideDataProvider.refreshAll());
		refreshGridButton.setWidthFull();

		// Create new group config
		createNewGroupConfigButton = new Button("Create new group config", new Icon(VaadinIcon.PLUS));
		createNewGroupConfigButton.addClickListener(buttonClickEvent -> addNewGroupConfigListener());
		createNewGroupConfigButton.setWidthFull();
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
		add(packageOverrideGrid);
		HorizontalLayout buttonLayout = new HorizontalLayout(createNewGroupConfigButton, refreshGridButton);
		buttonLayout.setWidthFull();
		add(buttonLayout);
		setSizeFull();
		setWidthFull();
	}

}
