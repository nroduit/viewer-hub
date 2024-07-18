package org.weasis.manager.front.views.i18n.component;

import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class I18nUpload extends HorizontalLayout {

	// Components
	private I18nFileUpload i18nFileUpload;

	public I18nUpload() {
		// File upload
		this.i18nFileUpload = new I18nFileUpload();
		this.i18nFileUpload.setWidth("50%");

		// Add components
		this.setAlignItems(Alignment.CENTER);
		this.add(this.i18nFileUpload);
	}

}
