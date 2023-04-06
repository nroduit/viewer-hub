package org.weasis.manager.front.model;

import java.util.function.Function;
import org.weasis.manager.back.entity.OverrideConfigEntity;

// TODO: to remove
public class OverrideConfigSpecRow {

	private String description;

	private String codeProperty;

	private Function<OverrideConfigEntity, Object> specSupplier;

	public OverrideConfigSpecRow(String description, String codeProperty,
			Function<OverrideConfigEntity, Object> specSupplier) {
		this.description = description;
		this.codeProperty = codeProperty;
		this.specSupplier = specSupplier;
	}

	public String getDescription() {
		return description;
	}

	public String getCodeProperty() {
		return codeProperty;
	}

	public Object getValue(OverrideConfigEntity overrideConfigEntity) {
		return overrideConfigEntity == null ? "" : specSupplier.apply(overrideConfigEntity);
	}

	public void setValue(OverrideConfigEntity overrideConfigEntity, String s) {
	}

}