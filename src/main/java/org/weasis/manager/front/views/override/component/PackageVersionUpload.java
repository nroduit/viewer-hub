package org.weasis.manager.front.views.override.component;

import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

public class PackageVersionUpload extends HorizontalLayout {

	// Components
	private PackageVersionFileUpload packageVersionFileUpload;

	public PackageVersionUpload() {
		// File upload
		this.packageVersionFileUpload = new PackageVersionFileUpload();
		this.packageVersionFileUpload.setWidth("100%");

		// Add components
		this.setAlignItems(FlexComponent.Alignment.CENTER);
		this.add(this.packageVersionFileUpload);
	}

	public PackageVersionFileUpload getPackageVersionFileUpload() {
		return this.packageVersionFileUpload;
	}

	public void setPackageVersionFileUpload(PackageVersionFileUpload packageVersionFileUpload) {
		this.packageVersionFileUpload = packageVersionFileUpload;
	}

}
