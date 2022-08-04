package org.weasis.manager.front.views.weasisconfig.association.component;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.Shortcuts;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;

/**
 * Dialog modal for user creation
 */
public class AssociationAddUserDialog extends Dialog {

	// Create button
	private Button createButton;

	// Binder
	Binder<TargetEntity> binder;

	/**
	 * Constructor
	 */
	public AssociationAddUserDialog() {

		setWidth("25%");
		setHeight("15%");
		setCloseOnEsc(false);
		setCloseOnOutsideClick(false);
		setModal(true);

		// --- Inputs ---
		binder = new Binder<>(TargetEntity.class);
		binder.setBean(new TargetEntity());

		// Target name
		TextField targetNameField = new TextField();
		targetNameField.setLabel("Target Name");
		targetNameField.setPlaceholder("Enter Target Name");
		binder.forField(targetNameField).withValidator(StringUtils::isNotBlank, "Target name is mandatory")
				.bind(TargetEntity::getName, TargetEntity::setName);

		// Target type
		ComboBox<TargetType> targetTypeComboBox = new ComboBox<>();
		targetTypeComboBox.setLabel("Target Type");
		targetTypeComboBox.setItemLabelGenerator(TargetType::getDescription);
		targetTypeComboBox.setPlaceholder("Select Target Type");
		targetTypeComboBox.setItems(TargetType.values());
		binder.forField(targetTypeComboBox).withValidator(Objects::nonNull, "Target type is mandatory")
				.bind(TargetEntity::getType, TargetEntity::setType);

		// Layout
		HorizontalLayout inputLayout = new HorizontalLayout();
		inputLayout.addAndExpand(targetNameField, targetTypeComboBox);
		inputLayout.setWidthFull();
		inputLayout.setSpacing(true);
		inputLayout.setAlignItems(FlexComponent.Alignment.CENTER);

		// --- Buttons ---
		// Create button
		createButton = new Button("Create");

		// Cancel button
		Button cancelButton = new Button("Cancel", event -> close());

		// Cancel action on ESC press
		Shortcuts.addShortcutListener(this, event -> close(), Key.ESCAPE);

		// Layout Button
		HorizontalLayout buttonLayout = new HorizontalLayout();
		buttonLayout.addAndExpand(createButton, cancelButton);
		buttonLayout.setWidthFull();
		buttonLayout.setSpacing(true);
		buttonLayout.setAlignItems(FlexComponent.Alignment.CENTER);

		// -- Add components ---
		add(inputLayout, buttonLayout);
	}

	public Button getCreateButton() {
		return createButton;
	}

	public void setCreateButton(Button createButton) {
		this.createButton = createButton;
	}

	public Binder<TargetEntity> getBinder() {
		return binder;
	}

	public void setBinder(Binder<TargetEntity> binder) {
		this.binder = binder;
	}

}
