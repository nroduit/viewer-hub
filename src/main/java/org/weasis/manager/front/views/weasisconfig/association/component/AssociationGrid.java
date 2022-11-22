package org.weasis.manager.front.views.weasisconfig.association.component;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.function.ValueProvider;
import org.vaadin.klaudeta.PaginatedGrid;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.model.AssociationModel;
import org.weasis.manager.back.model.AssociationModelFilter;
import org.weasis.manager.front.views.weasisconfig.association.AssociationDataProvider;

/**
 * Grid for the association view
 */
public class AssociationGrid extends PaginatedGrid<AssociationModel, AssociationModelFilter> {

	private static final long serialVersionUID = 7487292527201937763L;

	// Filter grid rows
	private transient AssociationModelFilter associationModelFilter;

	// Original data provider not filtered by the Paginated grid: currently the method
	// getDataProvider() of the PaginatedGrid returns a temporary filtered data provider:
	// https://github.com/Klaudeta/grid-pagination/issues/9
	// Used to refresh the grid
	private AssociationDataProvider<AssociationModel> originalDataProvider;

	// Value provider for column BelongToMemberOf
	private final ValueProvider<AssociationModel, MultiSelectComboBox<TargetEntity>> multiSelectComboBoxBelongToMemberOfValueProvider;

	/**
	 * Constructor
	 * @param originalDataProvider Original data provider
	 * @param multiSelectComboBoxBelongToMemberOfValueProvider Value provider for column
	 * BelongToMemberOf
	 */
	// public AssociationGrid(ListDataProvider<AssociationModel> originalDataProvider,
	public AssociationGrid(AssociationDataProvider<AssociationModel> originalDataProvider,
			ValueProvider<AssociationModel, MultiSelectComboBox<TargetEntity>> multiSelectComboBoxBelongToMemberOfValueProvider) {

		this.originalDataProvider = originalDataProvider;
		this.multiSelectComboBoxBelongToMemberOfValueProvider = multiSelectComboBoxBelongToMemberOfValueProvider;

		// Set size for the grid
		setWidthFull();
		// setHeightByRows(true);

		// Build columns
		// Target name
		Column<AssociationModel> targetNameColumn = addColumnTargetName();
		// Target Type
		Column<AssociationModel> targetTypeColumn = addColumnTargetType();
		// Belongs to/Member of
		Column<AssociationModel> belongToMemberOfColumn = addColumnBelongToMemberOf();

		// Create filters on rows
		createFiltersOnRows(targetNameColumn, targetTypeColumn, belongToMemberOfColumn);

		// Pagination
		// Sets the max number of items to be rendered on the grid for each page
		setPageSize(10);
		// Sets how many pages should be visible on the pagination before and/or after the
		// current selected page
		setPaginatorSize(2);
	}

	/**
	 * Add column target name
	 * @return column built
	 */
	private Column<AssociationModel> addColumnTargetName() {
		return addColumn(associationModel -> associationModel.getTarget().getName()).setHeader("Target Name")
				.setWidth("22%").setSortable(true).setKey("targetNameColumn");
	}

	/**
	 * Add column BelongToMemberOf
	 * @return column built
	 */
	private Column<AssociationModel> addColumnBelongToMemberOf() {
		return addComponentColumn(multiSelectComboBoxBelongToMemberOfValueProvider).setHeader("Belongs to / Member of")
				.setWidth("60%").setSortable(true).setKey("belongToMemberOfColumn");
	}

	/**
	 * Add column Target type
	 * @return column built
	 */
	private Column<AssociationModel> addColumnTargetType() {
		return addColumn(associationModel -> associationModel.getTarget().getType().getDescription())
				.setHeader("Target Type").setWidth("8%").setTextAlign(ColumnTextAlign.CENTER).setSortable(true)
				.setKey("targetTypeColumn");
	}

	/**
	 * Create filters on rows
	 * @param targetNameColumn Target Name Column
	 * @param targetTypeColumn Target Type Column
	 * @param belongToMemberOfColumn BelongToMemberOf Column
	 */
	private void createFiltersOnRows(Column<AssociationModel> targetNameColumn,
			Column<AssociationModel> targetTypeColumn, Column<AssociationModel> belongToMemberOfColumn) {
		// Filters
		HeaderRow filterRow = appendHeaderRow();
		associationModelFilter = new AssociationModelFilter();

		// Filters
		// Target filter
		createTargetNameFilter(targetNameColumn, filterRow);

		// Target Type
		createTargetTypeFilter(targetTypeColumn, filterRow);

		// Belong To / Member Of
		createBelongToMemberOfFilter(belongToMemberOfColumn, filterRow);
	}

	/**
	 * Create filter for belongToMemberOf Column
	 * @param belongToMemberOfColumn belongToMemberOf Column
	 * @param filterRow Filter row
	 */
	private void createBelongToMemberOfFilter(Column<AssociationModel> belongToMemberOfColumn, HeaderRow filterRow) {
		TextField belongToMemberOfField = new TextField();
		belongToMemberOfField.addValueChangeListener(event -> {
			associationModelFilter.setBelongToMemberOf(event.getValue());
			originalDataProvider.refreshAll();
		});

		belongToMemberOfField.setValueChangeMode(ValueChangeMode.EAGER);

		filterRow.getCell(belongToMemberOfColumn).setComponent(belongToMemberOfField);
		belongToMemberOfField.setSizeFull();
		belongToMemberOfField.setPlaceholder("Filter Belong To / Member Of");
	}

	/**
	 * Create filter for targetType Column
	 * @param targetTypeColumn targetType Column
	 * @param filterRow Filter row
	 */
	private void createTargetTypeFilter(Column<AssociationModel> targetTypeColumn, HeaderRow filterRow) {
		ComboBox<TargetType> targetTypeCombo = new ComboBox<>();
		targetTypeCombo.setPlaceholder("Filter Target Type");
		targetTypeCombo.setClearButtonVisible(true);
		targetTypeCombo.setItems(TargetType.values());
		targetTypeCombo.addValueChangeListener(event -> {
			associationModelFilter.setTargetType(targetTypeCombo.getValue());
			originalDataProvider.refreshAll();
		});
		filterRow.getCell(targetTypeColumn).setComponent(targetTypeCombo);
		targetTypeCombo.setSizeFull();
	}

	/**
	 * Create filter for targetName Column
	 * @param targetNameColumn targetName Column
	 * @param filterRow Filter row
	 */
	private void createTargetNameFilter(Column<AssociationModel> targetNameColumn, HeaderRow filterRow) {
		TextField targetNameField = new TextField();
		targetNameField.addValueChangeListener(event -> {
			associationModelFilter.setTargetName(event.getValue());
			originalDataProvider.refreshAll();
		});

		targetNameField.setValueChangeMode(ValueChangeMode.EAGER);

		filterRow.getCell(targetNameColumn).setComponent(targetNameField);
		targetNameField.setSizeFull();
		targetNameField.setPlaceholder("Filter Target Name");
	}

	public AssociationModelFilter getAssociationModelFilter() {
		return associationModelFilter;
	}

	public void setAssociationModelFilter(AssociationModelFilter associationModelFilter) {
		this.associationModelFilter = associationModelFilter;
	}

	public AssociationDataProvider<AssociationModel> getOriginalDataProvider() {
		return originalDataProvider;
	}

	public void setOriginalDataProvider(AssociationDataProvider<AssociationModel> originalDataProvider) {
		this.originalDataProvider = originalDataProvider;
	}

}
