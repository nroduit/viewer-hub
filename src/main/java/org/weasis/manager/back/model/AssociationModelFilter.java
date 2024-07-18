/*
 *
 *  * Copyright (c) 2022-2024 Weasis Team and other contributors.
 *  *
 *  * This program and the accompanying materials are made available under the terms of the Eclipse
 *  * Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  * License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *  *
 *  * SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.weasis.manager.back.model;

import org.weasis.manager.back.enums.TargetType;

/**
 * AssociationModel Filters
 */
public class AssociationModelFilter {

	private String targetName = "";

	private TargetType targetType;

	private String belongToMemberOf = "";

	public String getTargetName() {
		return this.targetName;
	}

	public void setTargetName(String targetName) {
		this.targetName = targetName;
	}

	public TargetType getTargetType() {
		return this.targetType;
	}

	public void setTargetType(TargetType targetType) {
		this.targetType = targetType;
	}

	public String getBelongToMemberOf() {
		return this.belongToMemberOf;
	}

	public void setBelongToMemberOf(String belongToMemberOf) {
		this.belongToMemberOf = belongToMemberOf;
	}

	/**
	 * Check if the row should be filtered
	 * @param associationModel Row to check
	 * @return true if the row should be kept, false otherwise
	 */
	// public boolean checkRow(AssociationModel associationModel) {
	// if (targetName.length() > 0
	// &&
	// !StringUtils.containsIgnoreCase(associationModel.getTarget().getName(),targetName))
	// {
	// return false;
	// }
	//
	// if (targetType != null && !Objects.equals(associationModel.getTarget().getType(),
	// targetType)) {
	// return false;
	// }
	//
	// return belongToMemberOf.length() <= 0 ||
	// associationModel.getBelongToMemberOf().stream().anyMatch(t -> StringUtils
	// .containsIgnoreCase(t.getName(), belongToMemberOf));
	// }

}
