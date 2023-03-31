package org.weasis.manager.front.views.override.component;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import java.util.ArrayList;
import java.util.List;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.enums.WeasisPropertyType;
import org.weasis.manager.front.model.OverrideConfigSpecRow;

public class PackageOverrideGrid extends Grid<OverrideConfigSpecRow> {

	public PackageOverrideGrid() {

		super();
		setWidthFull();
		// Themes of the grid
		addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);

		// TODO: to delete and replace by the result of a call at the repo: dataprovider?
		OverrideConfigEntity overrideConfigEntity = new OverrideConfigEntity();
		overrideConfigEntity.setWeasisName("Weasis");
		overrideConfigEntity.setFelixAutoInstall86("Install86");
		overrideConfigEntity.setFelixLogLevel("f level");

		// Add rows
		List<OverrideConfigSpecRow> rows = new ArrayList<>();
		rows.add(new OverrideConfigSpecRow(WeasisPropertyType.WEASIS_NAME.getDescription(),
				WeasisPropertyType.WEASIS_NAME.getCode(), OverrideConfigEntity::getWeasisName));
		// TODO
//		rows.add(new OverrideConfigSpecRow("FelixLogLevel", "code", OverrideConfigEntity::getFelixLogLevel));
//		rows.add(new OverrideConfigSpecRow("Install86", "code", OverrideConfigEntity::getFelixAutoInstall86));

		// TODO: dataprovider
		// TODO: appel au repo selon l event du PackageSelectionComponent
		// TODO: binder
		// TODO: double click pour modifier valeur du textfield : Non-Buffered
		// TODO: update
		// TODO: save new si target non encore présente dans la table override_config pour ce package version/launch config
		// => https://vaadin.com/docs/latest/components/grid#inline-editing-java-only
		// TODO: mapper les autres propriétés
		// TODO: filters

		addColumn(OverrideConfigSpecRow::getDescription).setHeader("Description")
			.setWidth("40%")
			.setSortable(false)
			.setKey("descriptionColumn");
		addColumn(OverrideConfigSpecRow::getCodeProperty).setHeader("Code")
			.setWidth("20%")
			.setSortable(false)
			.setKey("codeColumn");
		addColumn(o -> o.getValue(overrideConfigEntity)).setHeader("Value")
			.setWidth("40%")
			.setSortable(false)
			.setKey("valueColumn");

		setItems(rows);
	}

}
