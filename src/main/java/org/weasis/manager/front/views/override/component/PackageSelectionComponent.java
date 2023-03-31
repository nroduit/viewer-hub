package org.weasis.manager.front.views.override.component;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.front.components.BoxShadowComponent;

/**
 * Search bar to select the desired package version to override
 */
public class PackageSelectionComponent extends VerticalLayout {

	private ComboBox<PackageVersionEntity> packageVersionComboBox;

	private ComboBox<LaunchConfigEntity> launchConfigComboBox;

	private ComboBox<TargetEntity> targetComboBox;

	public PackageSelectionComponent() {
		setWidthFull();

		this.packageVersionComboBox = new ComboBox<>();
		this.launchConfigComboBox = new ComboBox<>();
		this.targetComboBox = new ComboBox<>();

		// Properties combobox
		packageVersionComboBox.setWidthFull();
		launchConfigComboBox.setWidthFull();
		targetComboBox.setWidthFull();
		packageVersionComboBox.setLabel("Package version");
		packageVersionComboBox.setItemLabelGenerator(i -> "%s%s".formatted(i.getVersionNumber(), i.getQualifier()));
		launchConfigComboBox.setLabel("Launch Config");
		launchConfigComboBox.setItemLabelGenerator(LaunchConfigEntity::getName);
		targetComboBox.setLabel("Group");
		targetComboBox.setItemLabelGenerator(TargetEntity::getName);

		// Package Selection layout
		HorizontalLayout packageSelectionLayout = new HorizontalLayout();
		packageSelectionLayout.setWidthFull();
		packageSelectionLayout.add(packageVersionComboBox, launchConfigComboBox, targetComboBox);
		BoxShadowComponent packageSelectionBoxShadowComponent = new BoxShadowComponent(packageSelectionLayout);
		packageSelectionBoxShadowComponent.getElement().getStyle().set("padding", "1%");
		packageSelectionBoxShadowComponent.getElement().getStyle().set("width", "44%");
		packageSelectionBoxShadowComponent.setWidthFull();
		add(packageSelectionBoxShadowComponent);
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

	public ComboBox<TargetEntity> getTargetComboBox() {
		return targetComboBox;
	}

	public void setTargetComboBox(ComboBox<TargetEntity> targetComboBox) {
		this.targetComboBox = targetComboBox;
	}

}
