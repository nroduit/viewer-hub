package org.weasis.manager.front.views.override.component;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.Shortcuts;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.data.binder.Binder;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.entity.TargetEntity;

import java.util.Objects;

/**
 * Dialog modal use to create an override config for a group with existing package version
 * and launch config
 */
public class AddGroupConfigDialog extends Dialog {

	// Create button
	private Button createButton;

	// Binder
	Binder<OverrideConfigEntity> binder;

	private ComboBox<PackageVersionEntity> packageVersionComboBox;

	private ComboBox<LaunchConfigEntity> launchConfigComboBox;

	private ComboBox<TargetEntity> groupComboBox;

	/**
	 * Constructor
	 */
	public AddGroupConfigDialog() {

		setWidth("30%");
		setHeight("15%");
		setCloseOnEsc(false);
		setCloseOnOutsideClick(false);
		setModal(true);

		// --- Inputs ---
		binder = new Binder<>(OverrideConfigEntity.class);
		binder.setBean(new OverrideConfigEntity());

		// Package version
		packageVersionComboBox = new ComboBox<>();
		packageVersionComboBox.setLabel("Package version");
		packageVersionComboBox.setItemLabelGenerator(packageVersionEntity -> packageVersionEntity.getQualifier() == null
				? packageVersionEntity.getVersionNumber()
				: packageVersionEntity.getVersionNumber() + packageVersionEntity.getQualifier());
		packageVersionComboBox.setPlaceholder("Select package version");
		binder.forField(packageVersionComboBox)
			.withValidator(Objects::nonNull, "Package version is mandatory")
			.bind(OverrideConfigEntity::getPackageVersion, OverrideConfigEntity::setPackageVersion);

		// Launch config
		launchConfigComboBox = new ComboBox<>();
		launchConfigComboBox.setLabel("Launch config");
		launchConfigComboBox.setItemLabelGenerator(LaunchConfigEntity::getName);
		launchConfigComboBox.setPlaceholder("Select launch config");
		binder.forField(launchConfigComboBox)
			.withValidator(Objects::nonNull, "Launch config is mandatory")
			.bind(OverrideConfigEntity::getLaunchConfig, OverrideConfigEntity::setLaunchConfig);

		// Group
		groupComboBox = new ComboBox<>();
		groupComboBox.setLabel("Group");
		groupComboBox.setItemLabelGenerator(TargetEntity::getName);
		groupComboBox.setPlaceholder("Select group");
		binder.forField(groupComboBox)
			.withValidator(Objects::nonNull, "Group is mandatory")
			.bind(OverrideConfigEntity::getTarget, OverrideConfigEntity::setTarget);

		// Layout
		HorizontalLayout inputLayout = new HorizontalLayout();
		inputLayout.addAndExpand(packageVersionComboBox, launchConfigComboBox, groupComboBox);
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

	public Binder<OverrideConfigEntity> getBinder() {
		return binder;
	}

	public void setBinder(Binder<OverrideConfigEntity> binder) {
		this.binder = binder;
	}

	public ComboBox<PackageVersionEntity> getPackageVersionComboBox() {
		return packageVersionComboBox;
	}

	public void setPackageVersionComboBox(ComboBox<PackageVersionEntity> packageVersionComboBox) {
		this.packageVersionComboBox = packageVersionComboBox;
	}

	public ComboBox<LaunchConfigEntity> getLaunchConfigComboBox() {
		return launchConfigComboBox;
	}

	public void setLaunchConfigComboBox(ComboBox<LaunchConfigEntity> launchConfigComboBox) {
		this.launchConfigComboBox = launchConfigComboBox;
	}

	public ComboBox<TargetEntity> getGroupComboBox() {
		return groupComboBox;
	}

	public void setGroupComboBox(ComboBox<TargetEntity> groupComboBox) {
		this.groupComboBox = groupComboBox;
	}

}
