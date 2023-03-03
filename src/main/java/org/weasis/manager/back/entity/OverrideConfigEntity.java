package org.weasis.manager.back.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.Table;

/**
 * Entity for the table override_config.
 */
@Entity
@Table(name = "override_config")
public class OverrideConfigEntity extends AuditEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = 5489704615651135697L;

	@EmbeddedId
	private OverrideConfigEntityPK overrideConfigEntityPK = new OverrideConfigEntityPK();

	private String name;

	@OneToOne
	@MapsId("packageVersionId")
	private PackageVersionEntity packageVersion;

	@OneToOne
	@MapsId("launchConfigId")
	private LaunchConfigEntity launchConfig;

	@ManyToOne
	@MapsId("targetId")
	private TargetEntity target;

	public OverrideConfigEntityPK getOverrideConfigEntityPK() {
		return overrideConfigEntityPK;
	}

	public void setOverrideConfigEntityPK(OverrideConfigEntityPK overrideConfigEntityPK) {
		this.overrideConfigEntityPK = overrideConfigEntityPK;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public LaunchConfigEntity getLaunchConfig() {
		return launchConfig;
	}

	public void setLaunchConfig(LaunchConfigEntity launchConfig) {
		this.launchConfig = launchConfig;
	}

	public TargetEntity getTarget() {
		return target;
	}

	public void setTarget(TargetEntity target) {
		this.target = target;
	}

	public PackageVersionEntity getPackageVersion() {
		return packageVersion;
	}

	public void setPackageVersion(PackageVersionEntity packageVersion) {
		this.packageVersion = packageVersion;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		OverrideConfigEntity that = (OverrideConfigEntity) o;
		return Objects.equals(overrideConfigEntityPK, that.overrideConfigEntityPK)
				&& Objects.equals(name, that.name) && Objects.equals(packageVersion,
				that.packageVersion) && Objects.equals(launchConfig, that.launchConfig)
				&& Objects.equals(target, that.target);
	}

	@Override
	public int hashCode() {
		return Objects.hash(overrideConfigEntityPK, name, packageVersion, launchConfig, target);
	}
}
