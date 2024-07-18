package org.weasis.manager.back.model;

import jakarta.validation.Valid;
import org.weasis.manager.back.entity.TargetEntity;

import java.util.List;
import java.util.Objects;

/**
 * Model used for display in the vaadin grid
 */
public class AssociationModel {

	// Target: User/Host/UserGroup/HostGroup
	@Valid
	private TargetEntity target;

	// Users/Hosts if target is a group or UserGroups/HostGroups if target is a user
	@Valid
	private List<TargetEntity> belongToMemberOf;

	/**
	 * Constructor
	 */
	public AssociationModel() {
		// Constructor
	}

	public TargetEntity getTarget() {
		return this.target;
	}

	public void setTarget(@Valid TargetEntity target) {
		this.target = target;
	}

	public List<TargetEntity> getBelongToMemberOf() {
		return this.belongToMemberOf;
	}

	public void setBelongToMemberOf(@Valid List<TargetEntity> belongToMemberOf) {
		this.belongToMemberOf = belongToMemberOf;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		AssociationModel that = (AssociationModel) o;
		return Objects.equals(this.target, that.target) && Objects.equals(this.belongToMemberOf, that.belongToMemberOf);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.target, this.belongToMemberOf);
	}

}
