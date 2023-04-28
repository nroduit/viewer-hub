package org.weasis.manager.front.components;

import com.vaadin.flow.component.Component;

public class UIUtil {

	private UIUtil() {
		// Private constructor to hide implicit one
	}

	/**
	 * Set tooltip on component
	 * @param component to modify
	 * @param tooltipText tool tip to add
	 */
	public static void setTooltip(Component component, String tooltipText) {
		component.getElement().setAttribute("title", tooltipText);
	}

}
