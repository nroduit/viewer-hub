package org.weasis.manager.front.views.override.component;

import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

public class PackageVersionUpload extends HorizontalLayout {

	// Components
	private PackageVersionFileUpload packageVersionFileUpload;

	public PackageVersionUpload() {
		// File upload
		packageVersionFileUpload = new PackageVersionFileUpload();
		packageVersionFileUpload.setWidth("100%");

		// Add components
		setAlignItems(FlexComponent.Alignment.CENTER);
		add(packageVersionFileUpload);
	}

	public PackageVersionFileUpload getPackageVersionFileUpload() {
		return packageVersionFileUpload;
	}

	public void setPackageVersionFileUpload(PackageVersionFileUpload packageVersionFileUpload) {
		this.packageVersionFileUpload = packageVersionFileUpload;
	}

}
