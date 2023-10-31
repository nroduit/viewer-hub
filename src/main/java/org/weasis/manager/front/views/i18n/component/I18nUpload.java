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
		i18nFileUpload = new I18nFileUpload();
		i18nFileUpload.setWidth("50%");

		// Add components
		setAlignItems(Alignment.CENTER);
		add(i18nFileUpload);
	}

}
