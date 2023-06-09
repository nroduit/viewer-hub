/*
 * Copyright (c) 2022 Karnak Team and other contributors.
 *
 * This program and the accompanying materials are made available under the terms of the Eclipse
 * Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 * License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 */
package org.weasis.manager.front.views.override.component;

import com.vaadin.flow.component.Unit;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import org.vaadin.klaudeta.PaginatedGrid;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.front.components.UIUtil;
import org.weasis.manager.front.views.override.OverrideDataProvider;

import java.io.Serial;

/**
 * Grid for the package override view
 */
public class PackageOverrideGrid extends PaginatedGrid<OverrideConfigEntity, OverrideConfigFilter> {

	// Tooltips
	public static final String TOOLTIP_FILTER_BY_PACKAGE_VERSION = "Filter by package version";

	public static final String TOOLTIP_FILTER_BY_LAUNCH_CONFIG = "Filter by launch config";

	public static final String TOOLTIP_FILTER_BY_GROUP = "Filter by group";

	@Serial
	private static final long serialVersionUID = 846447925124975065L;

	// Filter grid rows
	private OverrideConfigFilter overrideConfigFilter;

	// DataProvider
	private final OverrideDataProvider<OverrideConfigEntity> overrideDataProvider;

	private OverrideConfigGridItemDetail overrideConfigGridItemDetail;

	/**
	 * Constructor
	 * @param overrideDataProvider Data provider for override configs
	 */
	public PackageOverrideGrid(OverrideDataProvider<OverrideConfigEntity> overrideDataProvider) {
		super();
		this.overrideDataProvider = overrideDataProvider;

		// Set size for the grid
		setWidthFull();
		setHeight(90, Unit.PERCENTAGE);

		// Themes of the grid
		addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);

		// Build columns
		// Study uid
		Column<OverrideConfigEntity> packageVersionColumn = addColumnPackageVersion();
		// Serie uid
		Column<OverrideConfigEntity> launchConfigColumn = addColumnLaunchConfig();
		// Sop Instance uid
		Column<OverrideConfigEntity> groupColumn = addColumnGroup();

		// Item Details
		setItemDetailsRenderer(createOverrideConfigDetails());

		// Create filters on rows
		createFiltersOnRows(packageVersionColumn, launchConfigColumn, groupColumn);

		// Pagination
		// Sets the max number of items to be rendered on the grid for each page
		setPageSize(20);

		// Sets how many pages should be visible on the pagination before and/or after the
		// current selected page
		setPaginatorSize(2);
	}

	/**
	 * Create the renderer of the override config details
	 * @return the renderer created
	 */
	private ComponentRenderer<OverrideConfigGridItemDetail, OverrideConfigEntity> createOverrideConfigDetails() {
		overrideConfigGridItemDetail = new OverrideConfigGridItemDetail();
		return new ComponentRenderer<>(() -> overrideConfigGridItemDetail,
				OverrideConfigGridItemDetail::buildDetailsToDisplay);
	}

	/**
	 * Create filters
	 * @param packageVersionColumn Package Version Column
	 * @param launchConfigColumn launch config Column
	 * @param groupColumn group Column
	 */
	private void createFiltersOnRows(Column<OverrideConfigEntity> packageVersionColumn,
			Column<OverrideConfigEntity> launchConfigColumn, Column<OverrideConfigEntity> groupColumn) {
		// Filters
		HeaderRow filterRow = appendHeaderRow();
		overrideConfigFilter = new OverrideConfigFilter();

		// Package version filter
		createPackageVersionFilter(packageVersionColumn, filterRow);
		// Launch config filter
		createLaunchConfigFilter(launchConfigColumn, filterRow);
		// Group filter
		createGroupFilter(groupColumn, filterRow);
	}

	/**
	 * Creation of the filter for package version
	 * @param packageVersionColumn Column
	 * @param filterRow Row filter
	 */
	private void createPackageVersionFilter(Column<OverrideConfigEntity> packageVersionColumn, HeaderRow filterRow) {
		TextField packageVersionField = new TextField();
		packageVersionField.addValueChangeListener(event -> {
			overrideConfigFilter.setPackageVersion(event.getValue());
			overrideDataProvider.refreshAll();
		});
		packageVersionField.setValueChangeMode(ValueChangeMode.EAGER);
		filterRow.getCell(packageVersionColumn).setComponent(packageVersionField);
		packageVersionField.setSizeFull();
		packageVersionField.setPlaceholder("Filter package version");
		UIUtil.setTooltip(packageVersionField, TOOLTIP_FILTER_BY_PACKAGE_VERSION);
	}

	/**
	 * Creation of the filter for launch config
	 * @param launchConfigColumn Column
	 * @param filterRow Row filter
	 */
	private void createLaunchConfigFilter(Column<OverrideConfigEntity> launchConfigColumn, HeaderRow filterRow) {
		TextField launchConfigField = new TextField();
		launchConfigField.addValueChangeListener(event -> {
			overrideConfigFilter.setLaunchConfig(event.getValue());
			overrideDataProvider.refreshAll();
		});
		launchConfigField.setValueChangeMode(ValueChangeMode.EAGER);
		filterRow.getCell(launchConfigColumn).setComponent(launchConfigField);
		launchConfigField.setSizeFull();
		launchConfigField.setPlaceholder("Filter launch config");
		UIUtil.setTooltip(launchConfigField, TOOLTIP_FILTER_BY_LAUNCH_CONFIG);
	}

	/**
	 * Creation of the filter for groups
	 * @param groupColumn Column
	 * @param filterRow Row filter
	 */
	private void createGroupFilter(Column<OverrideConfigEntity> groupColumn, HeaderRow filterRow) {
		TextField groupField = new TextField();
		groupField.addValueChangeListener(event -> {
			overrideConfigFilter.setGroup(event.getValue());
			overrideDataProvider.refreshAll();
		});
		groupField.setValueChangeMode(ValueChangeMode.EAGER);
		filterRow.getCell(groupColumn).setComponent(groupField);
		groupField.setSizeFull();
		groupField.setPlaceholder("Filter group");
		UIUtil.setTooltip(groupField, TOOLTIP_FILTER_BY_GROUP);
	}

	/**
	 * Add column Package version
	 * @return column built
	 */
	private Column<OverrideConfigEntity> addColumnPackageVersion() {
		return addColumn(overrideConfigEntity -> overrideConfigEntity.getPackageVersion().getQualifier() == null
				? overrideConfigEntity.getPackageVersion().getVersionNumber()
				: overrideConfigEntity.getPackageVersion().getVersionNumber()
						+ overrideConfigEntity.getPackageVersion().getQualifier())
			.setHeader("Package version")
			.setWidth("20%")
			.setSortable(false)
			.setKey("packageVersionColumn");
	}

	/**
	 * Add column launch config
	 * @return column built
	 */
	private Column<OverrideConfigEntity> addColumnLaunchConfig() {
		return addColumn(overrideConfigEntity -> overrideConfigEntity.getLaunchConfig().getName())
			.setHeader("Launch config")
			.setWidth("20%")
			.setSortable(false)
			.setKey("launchConfigColumn");
	}

	/**
	 * Add column group
	 * @return column built
	 */
	private Column<OverrideConfigEntity> addColumnGroup() {
		return addColumn(overrideConfigEntity -> overrideConfigEntity.getTarget().getName()).setHeader("Group")
			.setWidth("20%")
			.setSortable(false)
			.setKey("groupColumn");
	}

	public OverrideConfigFilter getOverrideConfigFilter() {
		return overrideConfigFilter;
	}

	public void setOverrideConfigFilter(OverrideConfigFilter overrideConfigFilter) {
		this.overrideConfigFilter = overrideConfigFilter;
	}

	public OverrideDataProvider<OverrideConfigEntity> getOverrideDataProvider() {
		return overrideDataProvider;
	}

	public OverrideConfigGridItemDetail getOverrideConfigGridItemDetail() {
		return overrideConfigGridItemDetail;
	}

	public void setOverrideConfigGridItemDetail(OverrideConfigGridItemDetail overrideConfigGridItemDetail) {
		this.overrideConfigGridItemDetail = overrideConfigGridItemDetail;
	}

}
