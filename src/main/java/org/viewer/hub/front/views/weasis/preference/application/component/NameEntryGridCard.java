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

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.grid.editor.Editor;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.value.ValueChangeMode;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Card displaying a grid with the entries of a table (target, Weasis profile or module).
 * When editable, the entries can be added, renamed (inline) and deleted.
 */
public class NameEntryGridCard extends VerticalLayout {

	@Serial
	private static final long serialVersionUID = -3157385914026411462L;

	private static final int NAME_MAX_LENGTH = 100;

	private final String titleText;

	private final String label;

	private final NameEntryActions actions;

	private final boolean editable;

	private final List<NameEntry> entries = new ArrayList<>();

	private final ListDataProvider<NameEntry> dataProvider = new ListDataProvider<>(this.entries);

	private final Grid<NameEntry> grid = new Grid<>(NameEntry.class, false);

	private final H4 title = new H4();

	private final TextField filterField = new TextField();

	private final TextField nameField = new TextField();

	private final Button saveButton = new Button(new Icon(VaadinIcon.CHECK));

	/**
	 * Constructor
	 * @param titleText Title of the card (ex: Weasis Profiles)
	 * @param label Label of an entry (ex: Profile)
	 * @param actions Actions on the backing table
	 * @param editable true to allow add/edit/delete
	 */
	public NameEntryGridCard(String titleText, String label, NameEntryActions actions, boolean editable) {
		this.titleText = titleText;
		this.label = label;
		this.actions = actions;
		this.editable = editable;

		this.setPadding(true);
		this.setSpacing(false);
		this.setMinWidth("0");
		this.getStyle()
			.set("border", "1px solid color-mix(in srgb, var(--vaadin-text-color, currentColor) 10%, transparent)")
			.set("border-radius", "12px");

		this.add(this.createHeader(), this.createGrid());
	}

	/**
	 * Reload the entries from the database and keep the selection when still available
	 */
	public void reload() {
		if (this.editable && this.grid.getEditor().isOpen()) {
			this.grid.getEditor().cancel();
		}
		NameEntry previousSelection = this.getSelected();

		this.entries.clear();
		this.entries.addAll(this.actions.load());
		this.dataProvider.refreshAll();
		this.title.setText("%s (%d)".formatted(this.titleText, this.entries.size()));

		if (previousSelection != null) {
			NameEntry newSelection = this.entries.stream()
				.filter(e -> Objects.equals(e.getId(), previousSelection.getId()))
				.findFirst()
				.orElse(null);
			if (newSelection != null) {
				this.grid.select(newSelection);
			}
			else {
				this.grid.deselectAll();
			}
			this.actions.select(newSelection);
		}
	}

	/**
	 * @return the entry selected, null if none
	 */
	public NameEntry getSelected() {
		return this.grid.asSingleSelect().getValue();
	}

	private HorizontalLayout createHeader() {
		this.title.getStyle().set("margin", "0");

		this.filterField.setPlaceholder("Filter...");
		this.filterField.setPrefixComponent(VaadinIcon.SEARCH.create());
		this.filterField.setClearButtonVisible(true);
		this.filterField.setValueChangeMode(ValueChangeMode.EAGER);
		this.filterField.addValueChangeListener(e -> this.applyFilter());

		HorizontalLayout header = new HorizontalLayout(this.title, this.filterField);
		header.setWidthFull();
		header.setAlignItems(FlexComponent.Alignment.CENTER);
		header.expand(this.title);
		header.getStyle().set("margin-bottom", "16px");

		if (this.editable) {
			Button addButton = new Button("Add %s".formatted(this.label), new Icon(VaadinIcon.PLUS));
			addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
			addButton.addClickListener(e -> this.addEntry());
			header.add(addButton);
		}
		return header;
	}

	private Grid<NameEntry> createGrid() {
		this.grid.setWidthFull();
		this.grid.setHeight("250px");
		this.grid.setItems(this.dataProvider);

		Grid.Column<NameEntry> nameColumn = this.grid.addColumn(NameEntry::getName)
			.setHeader("Name")
			.setSortable(true)
			.setComparator(
					(a, b) -> String.CASE_INSENSITIVE_ORDER.compare(nullToEmpty(a.getName()), nullToEmpty(b.getName())))
			.setFlexGrow(1);
		this.grid.sort(GridSortOrder.asc(nameColumn).build());

		if (this.editable) {
			Grid.Column<NameEntry> actionsColumn = this.grid.addComponentColumn(this::createActionButtons)
				.setHeader("Actions")
				.setWidth("130px")
				.setFlexGrow(0);
			this.configureEditor(nameColumn, actionsColumn);
		}

		this.grid.asSingleSelect().addValueChangeListener(e -> {
			if (e.isFromClient() && (e.getValue() == null || !e.getValue().isNew())) {
				this.actions.select(e.getValue());
			}
		});

		return this.grid;
	}

	private void configureEditor(Grid.Column<NameEntry> nameColumn, Grid.Column<NameEntry> actionsColumn) {
		Editor<NameEntry> editor = this.grid.getEditor();
		Binder<NameEntry> binder = new Binder<>(NameEntry.class);
		editor.setBinder(binder);
		editor.setBuffered(true);

		this.nameField.setWidthFull();
		this.nameField.setMaxLength(NAME_MAX_LENGTH);
		this.nameField.setPlaceholder("%s name".formatted(this.label));
		this.nameField.setValueChangeMode(ValueChangeMode.EAGER);
		this.nameField.addKeyDownListener(Key.ENTER, e -> this.saveEditedEntry());
		this.nameField.addKeyDownListener(Key.ESCAPE, e -> editor.cancel());

		binder.forField(this.nameField)
			.asRequired("Name is required")
			.withValidator(name -> name.trim().length() <= NAME_MAX_LENGTH,
					"Name must not exceed %d characters".formatted(NAME_MAX_LENGTH))
			.withValidator(
					name -> editor.getItem() == null
							|| !this.actions.isNameAlreadyUsed(name.trim(), editor.getItem().getId()),
					"%s already exists".formatted(this.label))
			.bind(NameEntry::getName, NameEntry::setName);
		binder.addStatusChangeListener(e -> this.saveButton.setEnabled(binder.isValid()));
		nameColumn.setEditorComponent(this.nameField);

		this.saveButton.getElement().setAttribute("theme", "icon-button primary");
		this.saveButton.setTooltipText("Save");
		this.saveButton.addClickListener(e -> this.saveEditedEntry());

		Button cancelButton = new Button(new Icon(VaadinIcon.CLOSE_SMALL));
		cancelButton.getElement().setAttribute("theme", "icon-button");
		cancelButton.setTooltipText("Cancel");
		cancelButton.addClickListener(e -> editor.cancel());

		HorizontalLayout editorActions = new HorizontalLayout(this.saveButton, cancelButton);
		editorActions.setSpacing(true);
		actionsColumn.setEditorComponent(editorActions);

		editor.addOpenListener(e -> {
			this.saveButton.setEnabled(binder.isValid());
			this.nameField.focus();
		});
		// Close listener (not cancel): refreshAll() cancels the open editor, which would
		// recurse
		editor.addCloseListener(e -> {
			if (e.getItem() != null && e.getItem().isNew() && this.entries.remove(e.getItem())) {
				this.dataProvider.refreshAll();
			}
		});
	}

	private HorizontalLayout createActionButtons(NameEntry entry) {
		Button editButton = new Button(new Icon(VaadinIcon.EDIT));
		editButton.getElement().setAttribute("theme", "icon-button primary");
		editButton.setTooltipText("Edit %s".formatted(this.label.toLowerCase()));
		editButton.addClickListener(e -> this.editEntry(entry));

		Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
		deleteButton.getElement().setAttribute("theme", "icon-button primary error");
		deleteButton.setTooltipText("Delete %s".formatted(this.label.toLowerCase()));
		deleteButton.addClickListener(e -> this.confirmDelete(entry));

		HorizontalLayout layout = new HorizontalLayout(editButton, deleteButton);
		layout.setSpacing(true);
		return layout;
	}

	private void addEntry() {
		this.filterField.clear();
		NameEntry entry = new NameEntry(null, "");
		this.entries.add(entry);
		this.dataProvider.refreshAll();
		this.editEntry(entry);
	}

	private void editEntry(NameEntry entry) {
		Editor<NameEntry> editor = this.grid.getEditor();
		if (editor.isOpen()) {
			editor.cancel();
		}
		this.grid.scrollToItem(entry);
		editor.editItem(entry);
	}

	private void saveEditedEntry() {
		Editor<NameEntry> editor = this.grid.getEditor();
		NameEntry entry = editor.getItem();
		if (entry == null || !editor.getBinder().validate().isOk()) {
			return;
		}
		if (this.actions.save(entry, this.nameField.getValue().trim())) {
			String savedName = this.nameField.getValue().trim();
			editor.cancel();
			this.reload();
			this.entries.stream().filter(e -> savedName.equals(e.getName())).findFirst().ifPresent(saved -> {
				this.grid.select(saved);
				this.grid.scrollToItem(saved);
				this.actions.select(saved);
			});
		}
	}

	private void confirmDelete(NameEntry entry) {
		long count = this.actions.countPreferences(entry);
		ConfirmDialog dialog = new ConfirmDialog();
		if (count > 0) {
			dialog.setHeader("Cannot delete %s".formatted(this.label.toLowerCase()));
			dialog.setText("The %s '%s' is used by %d preference(s). Delete the related preferences first."
				.formatted(this.label.toLowerCase(), entry.getName(), count));
			dialog.setConfirmText("OK");
		}
		else {
			dialog.setHeader("Delete %s".formatted(this.label.toLowerCase()));
			dialog.setText("Are you sure you want to delete the %s '%s'? This action is irreversible."
				.formatted(this.label.toLowerCase(), entry.getName()));
			dialog.setCancelable(true);
			dialog.setConfirmText("Delete");
			dialog.setConfirmButtonTheme("error primary");
			dialog.addConfirmListener(e -> {
				if (this.actions.delete(entry)) {
					this.reload();
				}
			});
		}
		dialog.open();
	}

	private void applyFilter() {
		String filter = nullToEmpty(this.filterField.getValue()).trim().toLowerCase();
		this.dataProvider.setFilter(entry -> entry.isNew() || filter.isEmpty()
				|| nullToEmpty(entry.getName()).toLowerCase().contains(filter));
	}

	private static String nullToEmpty(String value) {
		return value == null ? "" : value;
	}

}
