package org.weasis.manager.front.views.association.component;

import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.grid.Grid;
import java.util.Collection;
import java.util.Objects;
import org.weasis.manager.back.entity.LaunchEntity;

/**
 * Grid which represents the Launch/LaunchConfig/LaunchPrefered
 */
@CssImport(value = "./styles/launch-grid.css", themeFor = "vaadin-grid")
public class LaunchGrid extends Grid<LaunchEntity> {

	private static final long serialVersionUID = -7613310574871406994L;

	/**
	 * Constructor
	 */
	public LaunchGrid() {
		// Set size for the grid
		setHeightByRows(true);

		// Build columns
		// Config name
		addColumnConfigName();
		// Prefered name
		addColumnPreferedName();
		// Prefered type
		addColumnPreferedType();
		// Value
		addColumnValue();
	}

	/**
	 * Add column config name
	 * @return column built
	 */
	private Column<LaunchEntity> addColumnConfigName() {
		return addColumn(launch -> launch.getAssociatedConfig().getName()).setHeader("Config Name")
			.setWidth("22%")
			.setSortable(true)
			.setKey("configNameColumn");
	}

	/**
	 * Add column prefered name
	 * @return column built
	 */
	private Column<LaunchEntity> addColumnPreferedName() {
		return addColumn(launch -> launch.getAssociatedPreferred().getName()).setHeader("Prefered Name")
			.setWidth("22%")
			.setSortable(true)
			.setKey("preferedNameColumn");
	}

	/**
	 * Add column prefered type
	 * @return column built
	 */
	private Column<LaunchEntity> addColumnPreferedType() {
		return addColumn(launch -> launch.getAssociatedPreferred().getType()).setHeader("Prefered Type")
			.setWidth("22%")
			.setSortable(true)
			.setKey("preferedTypeColumn");
	}

	/**
	 * Add column value
	 * @return column built
	 */
	private Column<LaunchEntity> addColumnValue() {
		return addColumn(LaunchEntity::getSelection).setHeader("Value")
			.setWidth("22%")
			.setSortable(true)
			.setKey("valueColumn");
	}

	/**
	 * Apply a css style to the rows corresponding to duplicates
	 * @param launchesDuplicate Duplicate launches to compare
	 */
	public void applyDuplicateRowStyle(Collection<LaunchEntity> launchesDuplicate) {
		setClassNameGenerator(launchEntity -> {
			if (launchesDuplicate.stream()
				.anyMatch(l -> Objects.equals(l.getAssociatedConfig(), launchEntity.getAssociatedConfig())
						&& Objects.equals(l.getAssociatedPreferred(), launchEntity.getAssociatedPreferred()))) {
				return "duplicate";
			}
			else {
				return null;
			}
		});
	}

}
