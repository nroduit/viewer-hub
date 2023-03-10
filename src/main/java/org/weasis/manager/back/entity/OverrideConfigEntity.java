package org.weasis.manager.back.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import org.weasis.manager.back.entity.properties.Felix;
import org.weasis.manager.back.entity.properties.Org;
import org.weasis.manager.back.entity.properties.Weasis;

/**
 * Entity for the table override_config.
 */
@Entity
@Table(name = "override_config")
@JsonIgnoreProperties(ignoreUnknown = true)
public class OverrideConfigEntity extends AuditEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = 5489704615651135697L;

	@EmbeddedId
	@JsonIgnore
	private OverrideConfigEntityPK overrideConfigEntityPK = new OverrideConfigEntityPK();

	@OneToOne
	@MapsId("packageVersionId")
	@JsonIgnore
	private PackageVersionEntity packageVersion;

	@OneToOne
	@MapsId("launchConfigId")
	@JsonIgnore
	private LaunchConfigEntity launchConfig;

	@ManyToOne
	@MapsId("targetId")
	@JsonIgnore
	private TargetEntity target;
	public OverrideConfigEntityPK getOverrideConfigEntityPK() {
		return overrideConfigEntityPK;
	}


	@JsonProperty("framework.system.packages.extra.basic")
	@Column(name = "framework_system_packages_extra_basic")
	private String frameworkSystemPackagesExtraBasic;

	@JsonProperty("weasis-dicom-viewer2d.all.rotationtoolbar.visible")
	@Column(name = "weasis_dicom_viewer2d_all_rotationtoolbar_visible")
	private String weasisDicomViewer2dAllRotationToolbarVisible;

	@JsonProperty("jpeg.lossy.rgb.manufacturer.list")
	@Column(name = "jpeg_lossy_rgb_manufacturer_list")
	private String jpegLossyRgbManufacturerList;

	@Embedded
	private Weasis weasis;

	@Embedded
	private Org org;

	@Embedded
	private Felix felix;

	public Weasis getWeasis() {
		return weasis;
	}

	public void setWeasis(Weasis weasis) {
		this.weasis = weasis;
	}

	public void setOverrideConfigEntityPK(OverrideConfigEntityPK overrideConfigEntityPK) {
		this.overrideConfigEntityPK = overrideConfigEntityPK;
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

	public String getFrameworkSystemPackagesExtraBasic() {
		return frameworkSystemPackagesExtraBasic;
	}

	public void setFrameworkSystemPackagesExtraBasic(String frameworkSystemPackagesExtraBasic) {
		this.frameworkSystemPackagesExtraBasic = frameworkSystemPackagesExtraBasic;
	}

	public String getWeasisDicomViewer2dAllRotationToolbarVisible() {
		return weasisDicomViewer2dAllRotationToolbarVisible;
	}

	public void setWeasisDicomViewer2dAllRotationToolbarVisible(
			String weasisDicomViewer2dAllRotationToolbarVisible) {
		this.weasisDicomViewer2dAllRotationToolbarVisible = weasisDicomViewer2dAllRotationToolbarVisible;
	}

	public String getJpegLossyRgbManufacturerList() {
		return jpegLossyRgbManufacturerList;
	}

	public void setJpegLossyRgbManufacturerList(String jpegLossyRgbManufacturerList) {
		this.jpegLossyRgbManufacturerList = jpegLossyRgbManufacturerList;
	}

	public Org getOrg() {
		return org;
	}

	public void setOrg(Org org) {
		this.org = org;
	}

	public Felix getFelix() {
		return felix;
	}

	public void setFelix(Felix felix) {
		this.felix = felix;
	}
}
