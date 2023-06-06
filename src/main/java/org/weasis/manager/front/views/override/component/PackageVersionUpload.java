package org.weasis.manager.front.views.override.component;

import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;

public class PackageVersionUpload extends HorizontalLayout {

	// Components
	private TextField packageVersionToUploadTextField;

	private PackageVersionFileUpload packageVersionFileUpload;

	public PackageVersionUpload() {
		// Upload version textField
		packageVersionToUploadTextField = new TextField();
		packageVersionToUploadTextField.setLabel("Enter package version to upload");
		packageVersionToUploadTextField.setPlaceholder("format xxx.xxx.xxx-QUALIFIER");
		packageVersionToUploadTextField.setWidth("20%");

		// File upload
		packageVersionFileUpload = new PackageVersionFileUpload();
		packageVersionFileUpload.setWidth("80%");

		// Add components
		setAlignItems(FlexComponent.Alignment.CENTER);
		add(packageVersionToUploadTextField, packageVersionFileUpload);
	}

	public TextField getPackageVersionToUploadTextField() {
		return packageVersionToUploadTextField;
	}

	public void setPackageVersionToUploadTextField(TextField packageVersionToUploadTextField) {
		this.packageVersionToUploadTextField = packageVersionToUploadTextField;
	}

	public PackageVersionFileUpload getPackageVersionFileUpload() {
		return packageVersionFileUpload;
	}

	public void setPackageVersionFileUpload(PackageVersionFileUpload packageVersionFileUpload) {
		this.packageVersionFileUpload = packageVersionFileUpload;
	}

}
