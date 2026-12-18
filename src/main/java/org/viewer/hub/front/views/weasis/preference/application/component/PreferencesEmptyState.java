/*
 *  Copyright (c) 2022-2026 Weasis Team and other contributors.
 *
 *  This program and the accompanying materials are made available under the terms of the Eclipse
 *  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 *  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.viewer.hub.front.views.weasis.preference.application.component;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Centered empty state of the preferences area: progress steps target/profile/module and
 * a callout explaining what is missing or that no preferences were found
 */
public class PreferencesEmptyState extends Div {

	@Serial
	private static final long serialVersionUID = 4467327541201946378L;

	// Aura colors with fallbacks
	private static final String TEXT = "var(--vaadin-text-color, #1f2430)";

	private static final String MUTED = "color-mix(in srgb, var(--vaadin-text-color, #1f2430) 60%, transparent)";

	private static final String BORDER = "color-mix(in srgb, var(--vaadin-text-color, #1f2430) 20%, transparent)";

	private static final String OK = "var(--aura-green, #188038)";

	private static final String INFO = "var(--aura-blue, #1a73e8)";

	private static final String WARN = "var(--aura-orange, #b06000)";

	private static final String[] STEP_LABELS = { "User", "Profile", "Module" };

	private final Div steps = new Div();

	private final Div callout = new Div();

	public PreferencesEmptyState() {
		this.setSizeFull();
		this.getStyle()
			.set("display", "flex")
			.set("flex-direction", "column")
			.set("align-items", "center")
			.set("justify-content", "center")
			.set("gap", "32px")
			.set("box-sizing", "border-box")
			.set("padding", "16px")
			.set("border-radius", "10px")
			.set("background", "color-mix(in srgb, var(--vaadin-text-color, #1f2430) 4%, transparent)");

		this.steps.getStyle().set("display", "flex").set("align-items", "flex-start").set("justify-content", "center");

		this.add(this.steps, this.callout);
		this.update(null, null, null);
	}

	/**
	 * Update the steps and the callout according to the selection
	 * @param target selected target name, null if none
	 * @param profile selected profile name, null if none
	 * @param module selected module name, null if none
	 */
	public void update(String target, String profile, String module) {
		String[] values = { target, profile, module };

		this.steps.removeAll();
		IntStream.range(0, values.length).forEach(i -> {
			if (i > 0) {
				this.steps.add(this.createLine(values[i - 1] != null && values[i] != null));
			}
			this.steps.add(this.createStep(i, values[i]));
		});

		this.callout.removeAll();
		List<String> missing = new ArrayList<>();
		if (target == null) {
			missing.add("a user");
		}
		if (profile == null) {
			missing.add("a Weasis profile");
		}
		if (module == null) {
			missing.add("a Weasis module");
		}

		if (missing.isEmpty()) {
			this.fillCallout(VaadinIcon.WARNING, WARN, "No preferences found",
					"Nothing is stored for %s / %s / %s.".formatted(target, profile, module));
		}
		else {
			this.fillCallout(VaadinIcon.INFO_CIRCLE, INFO, "Select an entry in each table",
					"Missing: %s.".formatted(joinMissing(missing)));
		}
	}

	private Component createStep(int index, String value) {
		boolean done = value != null;

		Div dot = new Div();
		dot.getStyle()
			.set("width", "60px")
			.set("height", "60px")
			.set("border-radius", "50%")
			.set("display", "flex")
			.set("align-items", "center")
			.set("justify-content", "center")
			.set("font-weight", "600")
			.set("font-size", "22px")
			.set("box-sizing", "border-box")
			.set("border", done ? "3px solid " + OK : "3px dashed " + BORDER)
			.set("background", done ? "color-mix(in srgb, " + OK + " 12%, transparent)" : "transparent")
			.set("color", done ? OK : MUTED);
		if (done) {
			Icon check = VaadinIcon.CHECK.create();
			check.setSize("28px");
			dot.add(check);
		}
		else {
			dot.setText(String.valueOf(index + 1));
		}

		Span label = new Span(STEP_LABELS[index]);
		label.getStyle().set("font-size", "16px").set("font-weight", "600").set("color", MUTED);

		Span valueSpan = new Span(done ? value : "");
		valueSpan.getStyle()
			.set("font-size", "15px")
			.set("color", TEXT)
			.set("min-height", "20px")
			.set("max-width", "160px")
			.set("overflow", "hidden")
			.set("text-overflow", "ellipsis")
			.set("white-space", "nowrap");
		if (done) {
			valueSpan.getElement().setAttribute("title", value);
		}

		Div step = new Div(dot, label, valueSpan);
		step.getStyle()
			.set("display", "flex")
			.set("flex-direction", "column")
			.set("align-items", "center")
			.set("gap", "8px")
			.set("width", "160px");
		return step;
	}

	private Component createLine(boolean done) {
		Div line = new Div();
		line.getStyle()
			.set("width", "80px")
			.set("height", "3px")
			.set("margin-top", "29px")
			.set("background", done ? OK : BORDER);
		return line;
	}

	private void fillCallout(VaadinIcon vaadinIcon, String color, String titleText, String text) {
		this.callout.getStyle()
			.set("display", "flex")
			.set("gap", "16px")
			.set("align-items", "flex-start")
			.set("text-align", "left")
			.set("max-width", "640px")
			.set("padding", "20px 24px")
			.set("border-radius", "12px")
			.set("background", "color-mix(in srgb, " + color + " 10%, transparent)")
			.set("border-left", "5px solid " + color);

		Icon icon = vaadinIcon.create();
		icon.setSize("30px");
		icon.getStyle().set("color", color).set("flex-shrink", "0").set("margin-top", "1px");

		Div title = new Div(titleText);
		title.getStyle().set("font-weight", "600").set("font-size", "19px").set("margin-bottom", "4px");
		Div description = new Div(text);
		description.getStyle().set("font-size", "16px").set("color", MUTED);

		this.callout.add(icon, new Div(title, description));
	}

	private static String joinMissing(List<String> missing) {
		if (missing.size() == 1) {
			return missing.getFirst();
		}
		return String.join(", ", missing.subList(0, missing.size() - 1)) + " and " + missing.getLast();
	}

}
