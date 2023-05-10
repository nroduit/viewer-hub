package org.weasis.manager.back.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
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

	// =====================================
	// ========== Properties ===============
	// =====================================

	@JsonProperty("framework.system.packages.extra.basic")
	@Column(name = "framework_system_packages_extra_basic")
	private String frameworkSystemPackagesExtraBasic;

	@JsonProperty("weasis-dicom-viewer2d.all.rotationtoolbar.visible")
	@Column(name = "weasis_dicom_viewer2d_all_rotationtoolbar_visible")
	private String weasisDicomViewer2dAllRotationToolbarVisible;

	@JsonProperty("jpeg.lossy.rgb.manufacturer.list")
	@Column(name = "jpeg_lossy_rgb_manufacturer_list")
	private String jpegLossyRgbManufacturerList;

	@JsonProperty("weasis.name")
	@Column(name = "weasis_name")
	private String weasisName;

	@JsonProperty("weasis.version")
	@Column(name = "weasis_version")
	private String weasisVersion;

	@JsonProperty("weasis.profile")
	@Column(name = "weasis_profile")
	private String weasisProfile;

	@JsonProperty("weasis.aet")
	@Column(name = "weasis_aet")
	private String weasisAet;

	@JsonProperty("weasis.releasenotes")
	@Column(name = "weasis_release_notes")
	private String weasisReleaseNotes;

	@JsonProperty("weasis.copyrights")
	@Column(name = "weasis_copyrights")
	private String weasisCopyrights;

	@JsonProperty("weasis.update.release")
	@Column(name = "weasis_update_release")
	private String weasisUpdateRelease;

	@JsonProperty("weasis.main.ui")
	@Column(name = "weasis_main_ui")
	private String weasisMainUi;

	@JsonProperty("weasis.resources.url")
	@Column(name = "weasis_resources_url")
	private String weasisResourcesUrl;

	@JsonProperty("weasis.help.online")
	@Column(name = "weasis_help_online")
	private String weasisHelpOnline;

	@JsonProperty("weasis.help.shortcuts")
	@Column(name = "weasis_help_shortcuts")
	private String weasisHelpShortcuts;

	@JsonProperty("weasis.look.macosx")
	@Column(name = "weasis_look_macosx")
	private String weasisLookMacosx;

	@JsonProperty("weasis.look")
	@Column(name = "weasis_look")
	private String weasisLook;

	@JsonProperty("weasis.contextmenu.lutShape")
	@Column(name = "weasis_contextmenu_lutshape")
	private String weasisContextmenuLutShape;

	@JsonProperty("weasis.contextmenu.lut")
	@Column(name = "weasis_contextmenu_lut")
	private String weasisContextmenuLut;

	@JsonProperty("weasis.contextmenu.filter")
	@Column(name = "weasis_contextmenu_filter")
	private String weasisContextmenuFilter;

	@JsonProperty("weasis.min.native.version")
	@Column(name = "weasis_min_native_version")
	private String weasisMinNativeVersion;

	@JsonProperty("weasis.clean.previous.version")
	@Column(name = "weasis_clean_previous_version")
	private String weasisCleanPreviousVersion;

	@JsonProperty("weasis.portable.dicom.directory")
	@Column(name = "weasis_portable_dicom_directory")
	private String weasisPortableDicomDirectory;

	@JsonProperty("weasis.all.cinetoolbar.visible")
	@Column(name = "weasis_all_cinetoolbar_visible")
	private String weasisAllCinetoolbarVisible;

	@JsonProperty("weasis.all.keyobjecttoolbar.visible")
	@Column(name = "weasis_all_keyobjecttoolbar_visible")
	private String weasisAllKeyobjecttoolbarVisible;

	@JsonProperty("weasis.theme.macosx")
	@Column(name = "weasis_theme_macosx")
	private String weasisThemeMacosx;

	@JsonProperty("weasis.theme")
	@Column(name = "weasis_theme")
	private String weasisTheme;

	@JsonProperty("weasis.acquire.meta.global.display")
	@Column(name = "weasis_acquire_meta_global_display")
	private String weasisAcquireMetaGlobalDisplay;

	@JsonProperty("weasis.acquire.meta.global.edit")
	@Column(name = "weasis_acquire_meta_global_edit")
	private String weasisAcquireMetaGlobalEdit;

	@JsonProperty("weasis.acquire.meta.global.required")
	@Column(name = "weasis_acquire_meta_global_required")
	private String weasisAcquireMetaGlobalRequired;

	@JsonProperty("weasis.acquire.meta.series.display")
	@Column(name = "weasis_acquire_meta_series_display")
	private String weasisAcquireMetaSeriesDisplay;

	@JsonProperty("weasis.acquire.meta.series.edit")
	@Column(name = "weasis_acquire_meta_series_edit")
	private String weasisAcquireMetaSeriesEdit;

	@JsonProperty("weasis.acquire.meta.series.required")
	@Column(name = "weasis_acquire_meta_series_required")
	private String weasisAcquireMetaSeriesRequired;

	@JsonProperty("weasis.acquire.meta.image.display")
	@Column(name = "weasis_acquire_meta_image_display")
	private String weasisAcquireMetaImageDisplay;

	@JsonProperty("weasis.acquire.meta.image.edit")
	@Column(name = "weasis_acquire_meta_image_edit")
	private String weasisAcquireMetaImageEdit;

	@JsonProperty("weasis.acquire.meta.image.required")
	@Column(name = "weasis_acquire_meta_image_required")
	private String weasisAcquireMetaImageRequired;

	@JsonProperty("weasis.show.disclaimer")
	@Column(name = "weasis_show_disclaimer")
	private String weasisShowDisclaimer;

	@JsonProperty("weasis-base-viewer2d.all.rotationtoolbar.enable")
	@Column(name = "weasis_base_viewer2d_all_rotationtoolbar_enable")
	private String weasisBaseViewer2dAllRotationtoolbarEnable;

	@JsonProperty("weasis-base-viewer2d.all.importtoolbar.enable")
	@Column(name = "weasis_base_viewer2d_all_importtoolbar_enable")
	private String weasisBaseViewer2dAllImporttoolbarEnable;

	@JsonProperty("weasis-base-viewer2d.all.minitool.enable")
	@Column(name = "weasis_base_viewer2d_all_minitool_enable")
	private String weasisBaseViewer2dAllMinitoolEnable;

	@JsonProperty("weasis-base-viewer2d.all.imagetool.enable")
	@Column(name = "weasis_base_viewer2d_all_imagetool_enable")
	private String weasisBaseViewer2dAllImagetoolEnable;

	@JsonProperty("weasis-base-viewer2d.all.measuretool.enable")
	@Column(name = "weasis_base_viewer2d_all_measuretool_enable")
	private String weasisBaseViewer2dAllMeasuretoolEnable;

	@JsonProperty("weasis.toolbar.mouse.left")
	@Column(name = "weasis_toolbar_mouse_left")
	private String weasisToolbarMouseLeft;

	@JsonProperty("weasis.toolbar.mouse.middle")
	@Column(name = "weasis_toolbar_mouse_middle")
	private String weasisToolbarMouseMiddle;

	@JsonProperty("weasis.toolbar.mouse.right")
	@Column(name = "weasis_toolbar_mouse_right")
	private String weasisToolbarMouseRight;

	@JsonProperty("weasis.toolbar.mouse.wheel")
	@Column(name = "weasis_toolbar_mouse_wheel")
	private String weasisToolbarMouseWheel;

	@JsonProperty("weasis.toolbar.layout.button")
	@Column(name = "weasis_toolbar_layout_button")
	private String weasisToolbarLayoutButton;

	@JsonProperty("weasis.toolbar.synch.button")
	@Column(name = "weasis_toolbar_synch_button")
	private String weasisToolbarSynchButton;

	@JsonProperty("org.osgi.framework.system.packages.extra")
	@Column(name = "org_osgi_framework_system_packages_extra")
	private String orgOsgiFrameworkSystemPackagesExtra;

	@JsonProperty("org.osgi.framework.storage")
	@Column(name = "org_osgi_framework_storage")
	private String orgOsgiFrameworkStorage;

	@JsonProperty("org.osgi.framework.storage.clean")
	@Column(name = "org_osgi_framework_storage_clean")
	private String orgOsgiFrameworkStorageClean;

	@JsonProperty("org.osgi.framework.startlevel.beginning")
	@Column(name = "org_osgi_framework_startlevel_beginning")
	private String orgOsgiFrameworkStartLevelBeginning;

	@JsonProperty("org.apache.sling.commons.log.level")
	@Column(name = "org_apache_sling_commons_log_level")
	private String orgApacheSlingCommonsLogLevel;

	@JsonProperty("org.weasis.base.explorer.DefaultExplorerFactory")
	@Column(name = "org_weasis_base_explorer_default_explorer_factory")
	private String orgWeasisBaseExplorerDefaultExplorerFactory;

	@JsonProperty("org.weasis.dicom.explorer.MimeSystemAppFactory")
	@Column(name = "org_weasis_dicom_explorer_mime_system_app_factory")
	private String orgWeasisDicomExplorerMimeSystemAppFactory;

	@JsonProperty("org.weasis.dicom.explorer.DicomExplorerFactory")
	@Column(name = "org_weasis_dicom_explorer_dicom_explorer_factory")
	private String orgWeasisDicomExplorerDicomExplorerFactory;

	@JsonProperty("org.weasis.dicom.explorer.pref.WadoPrefFactory")
	@Column(name = "org_weasis_dicom_explorer_pref_wado_pref_factory")
	private String orgWeasisDicomExplorerPrefWadoPrefFactory;

	@JsonProperty("org.weasis.dicom.explorer.pref.download.SeriesDownloadPrefFactory")
	@Column(name = "org_weasis_dicom_expl_pref_dld_series_dld_pref_factory")
	private String orgWeasisDicomExplorerPrefDownloadSeriesDownloadPrefFactory;

	@JsonProperty("org.weasis.dicom.explorer.pref.node.DicomNodePrefFactory")
	@Column(name = "org_weasis_dicom_explorer_pref_node_dicom_node_pref_factory")
	private String orgWeasisDicomExplorerPrefNodeDicomNodePrefFactory;

	@JsonProperty("felix.startlevel.bundle")
	@Column(name = "felix_startlevel_bundle")
	private String felixStartlevelBundle;

	@JsonProperty("felix.native.processor.alias.arm_le")
	@Column(name = "felix_native_processor_alias_arm_le")
	private String felixNativeProcessorAliasArmLe;

	@JsonProperty("felix.log.level")
	@Column(name = "felix_log_level")
	private String felixLogLevel;

	@JsonProperty("felix.cache.rootdir")
	@Column(name = "felix_cache_rootdir")
	private String felixCacheRootDir;

	@JsonProperty("felix.auto.start.1")
	@Column(name = "felix_auto_start_1")
	private String felixAutoStart1;

	@JsonProperty("felix.auto.start.2")
	@Column(name = "felix_auto_start_2")
	private String felixAutoStart2;

	@JsonProperty("felix.auto.start.3")
	@Column(name = "felix_auto_start_3")
	private String felixAutoStart3;

	@JsonProperty("felix.auto.start.5")
	@Column(name = "felix_auto_start_5")
	private String felixAutoStart5;

	@JsonProperty("felix.auto.start.7")
	@Column(name = "felix_auto_start_7")
	private String felixAutoStart7;

	@JsonProperty("felix.auto.start.10")
	@Column(name = "felix_auto_start_10")
	private String felixAutoStart10;

	@JsonProperty("felix.auto.start.12")
	@Column(name = "felix_auto_start_12")
	private String felixAutoStart12;

	@JsonProperty("felix.auto.start.15")
	@Column(name = "felix_auto_start_15")
	private String felixAutoStart15;

	@JsonProperty("felix.auto.install.23")
	@Column(name = "felix_auto_install_23")
	private String felixAutoInstall23;

	@JsonProperty("felix.auto.start.30")
	@Column(name = "felix_auto_start_30")
	private String felixAutoStart30;

	@JsonProperty("felix.auto.start.35")
	@Column(name = "felix_auto_start_35")
	private String felixAutoStart35;

	@JsonProperty("felix.auto.start.40")
	@Column(name = "felix_auto_start_40")
	private String felixAutoStart40;

	@JsonProperty("felix.auto.start.60")
	@Column(name = "felix_auto_start_60")
	private String felixAutoStart60;

	@JsonProperty("felix.auto.start.70")
	@Column(name = "felix_auto_start_70")
	private String felixAutoStart70;

	@JsonProperty("felix.auto.start.75")
	@Column(name = "felix_auto_start_75")
	private String felixAutoStart75;

	@JsonProperty("felix.auto.start.85")
	@Column(name = "felix_auto_start_85")
	private String felixAutoStart85;

	@JsonProperty("felix.auto.install.86")
	@Column(name = "felix_auto_install_86")
	private String felixAutoInstall86;

	@JsonProperty("felix.auto.start.100")
	@Column(name = "felix_auto_start_100")
	private String felixAutoStart100;

	@JsonProperty("felix.auto.start.110")
	@Column(name = "felix_auto_start_110")
	private String felixAutoStart110;

	@JsonProperty("felix.auto.start.115")
	@Column(name = "felix_auto_start_115")
	private String felixAutoStart115;

	@JsonProperty("felix.auto.start.120")
	@Column(name = "felix_auto_start_120")
	private String felixAutoStart120;

	@JsonProperty("felix.auto.install.121")
	@Column(name = "felix_auto_install_121")
	private String felixAutoInstall121;

	@JsonProperty("felix.auto.start.45")
	@Column(name = "felix_auto_start_45")
	private String felixAutoStart45;

	public OverrideConfigEntityPK getOverrideConfigEntityPK() {
		return overrideConfigEntityPK;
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

	public void setWeasisDicomViewer2dAllRotationToolbarVisible(String weasisDicomViewer2dAllRotationToolbarVisible) {
		this.weasisDicomViewer2dAllRotationToolbarVisible = weasisDicomViewer2dAllRotationToolbarVisible;
	}

	public String getJpegLossyRgbManufacturerList() {
		return jpegLossyRgbManufacturerList;
	}

	public void setJpegLossyRgbManufacturerList(String jpegLossyRgbManufacturerList) {
		this.jpegLossyRgbManufacturerList = jpegLossyRgbManufacturerList;
	}

	public String getWeasisName() {
		return weasisName;
	}

	public void setWeasisName(String weasisName) {
		this.weasisName = weasisName;
	}

	public String getWeasisVersion() {
		return weasisVersion;
	}

	public void setWeasisVersion(String weasisVersion) {
		this.weasisVersion = weasisVersion;
	}

	public String getWeasisProfile() {
		return weasisProfile;
	}

	public void setWeasisProfile(String weasisProfile) {
		this.weasisProfile = weasisProfile;
	}

	public String getWeasisAet() {
		return weasisAet;
	}

	public void setWeasisAet(String weasisAet) {
		this.weasisAet = weasisAet;
	}

	public String getWeasisReleaseNotes() {
		return weasisReleaseNotes;
	}

	public void setWeasisReleaseNotes(String weasisReleaseNotes) {
		this.weasisReleaseNotes = weasisReleaseNotes;
	}

	public String getWeasisCopyrights() {
		return weasisCopyrights;
	}

	public void setWeasisCopyrights(String weasisCopyrights) {
		this.weasisCopyrights = weasisCopyrights;
	}

	public String getWeasisUpdateRelease() {
		return weasisUpdateRelease;
	}

	public void setWeasisUpdateRelease(String weasisUpdateRelease) {
		this.weasisUpdateRelease = weasisUpdateRelease;
	}

	public String getWeasisMainUi() {
		return weasisMainUi;
	}

	public void setWeasisMainUi(String weasisMainUi) {
		this.weasisMainUi = weasisMainUi;
	}

	public String getWeasisResourcesUrl() {
		return weasisResourcesUrl;
	}

	public void setWeasisResourcesUrl(String weasisResourcesUrl) {
		this.weasisResourcesUrl = weasisResourcesUrl;
	}

	public String getWeasisHelpOnline() {
		return weasisHelpOnline;
	}

	public void setWeasisHelpOnline(String weasisHelpOnline) {
		this.weasisHelpOnline = weasisHelpOnline;
	}

	public String getWeasisHelpShortcuts() {
		return weasisHelpShortcuts;
	}

	public void setWeasisHelpShortcuts(String weasisHelpShortcuts) {
		this.weasisHelpShortcuts = weasisHelpShortcuts;
	}

	public String getWeasisLookMacosx() {
		return weasisLookMacosx;
	}

	public void setWeasisLookMacosx(String weasisLookMacosx) {
		this.weasisLookMacosx = weasisLookMacosx;
	}

	public String getWeasisLook() {
		return weasisLook;
	}

	public void setWeasisLook(String weasisLook) {
		this.weasisLook = weasisLook;
	}

	public String getWeasisContextmenuLutShape() {
		return weasisContextmenuLutShape;
	}

	public void setWeasisContextmenuLutShape(String weasisContextmenuLutShape) {
		this.weasisContextmenuLutShape = weasisContextmenuLutShape;
	}

	public String getWeasisContextmenuLut() {
		return weasisContextmenuLut;
	}

	public void setWeasisContextmenuLut(String weasisContextmenuLut) {
		this.weasisContextmenuLut = weasisContextmenuLut;
	}

	public String getWeasisContextmenuFilter() {
		return weasisContextmenuFilter;
	}

	public void setWeasisContextmenuFilter(String weasisContextmenuFilter) {
		this.weasisContextmenuFilter = weasisContextmenuFilter;
	}

	public String getWeasisMinNativeVersion() {
		return weasisMinNativeVersion;
	}

	public void setWeasisMinNativeVersion(String weasisMinNativeVersion) {
		this.weasisMinNativeVersion = weasisMinNativeVersion;
	}

	public String getWeasisCleanPreviousVersion() {
		return weasisCleanPreviousVersion;
	}

	public void setWeasisCleanPreviousVersion(String weasisCleanPreviousVersion) {
		this.weasisCleanPreviousVersion = weasisCleanPreviousVersion;
	}

	public String getWeasisPortableDicomDirectory() {
		return weasisPortableDicomDirectory;
	}

	public void setWeasisPortableDicomDirectory(String weasisPortableDicomDirectory) {
		this.weasisPortableDicomDirectory = weasisPortableDicomDirectory;
	}

	public String getWeasisAllCinetoolbarVisible() {
		return weasisAllCinetoolbarVisible;
	}

	public void setWeasisAllCinetoolbarVisible(String weasisAllCinetoolbarVisible) {
		this.weasisAllCinetoolbarVisible = weasisAllCinetoolbarVisible;
	}

	public String getWeasisAllKeyobjecttoolbarVisible() {
		return weasisAllKeyobjecttoolbarVisible;
	}

	public void setWeasisAllKeyobjecttoolbarVisible(String weasisAllKeyobjecttoolbarVisible) {
		this.weasisAllKeyobjecttoolbarVisible = weasisAllKeyobjecttoolbarVisible;
	}

	public String getOrgOsgiFrameworkSystemPackagesExtra() {
		return orgOsgiFrameworkSystemPackagesExtra;
	}

	public void setOrgOsgiFrameworkSystemPackagesExtra(String orgOsgiFrameworkSystemPackagesExtra) {
		this.orgOsgiFrameworkSystemPackagesExtra = orgOsgiFrameworkSystemPackagesExtra;
	}

	public String getOrgOsgiFrameworkStorage() {
		return orgOsgiFrameworkStorage;
	}

	public void setOrgOsgiFrameworkStorage(String orgOsgiFrameworkStorage) {
		this.orgOsgiFrameworkStorage = orgOsgiFrameworkStorage;
	}

	public String getOrgOsgiFrameworkStorageClean() {
		return orgOsgiFrameworkStorageClean;
	}

	public void setOrgOsgiFrameworkStorageClean(String orgOsgiFrameworkStorageClean) {
		this.orgOsgiFrameworkStorageClean = orgOsgiFrameworkStorageClean;
	}

	public String getOrgOsgiFrameworkStartLevelBeginning() {
		return orgOsgiFrameworkStartLevelBeginning;
	}

	public void setOrgOsgiFrameworkStartLevelBeginning(String orgOsgiFrameworkStartLevelBeginning) {
		this.orgOsgiFrameworkStartLevelBeginning = orgOsgiFrameworkStartLevelBeginning;
	}

	public String getOrgApacheSlingCommonsLogLevel() {
		return orgApacheSlingCommonsLogLevel;
	}

	public void setOrgApacheSlingCommonsLogLevel(String orgApacheSlingCommonsLogLevel) {
		this.orgApacheSlingCommonsLogLevel = orgApacheSlingCommonsLogLevel;
	}

	public String getFelixStartlevelBundle() {
		return felixStartlevelBundle;
	}

	public void setFelixStartlevelBundle(String felixStartlevelBundle) {
		this.felixStartlevelBundle = felixStartlevelBundle;
	}

	public String getFelixNativeProcessorAliasArmLe() {
		return felixNativeProcessorAliasArmLe;
	}

	public void setFelixNativeProcessorAliasArmLe(String felixNativeProcessorAliasArmLe) {
		this.felixNativeProcessorAliasArmLe = felixNativeProcessorAliasArmLe;
	}

	public String getFelixLogLevel() {
		return felixLogLevel;
	}

	public void setFelixLogLevel(String felixLogLevel) {
		this.felixLogLevel = felixLogLevel;
	}

	public String getFelixCacheRootDir() {
		return felixCacheRootDir;
	}

	public void setFelixCacheRootDir(String felixCacheRootDir) {
		this.felixCacheRootDir = felixCacheRootDir;
	}

	public String getFelixAutoStart1() {
		return felixAutoStart1;
	}

	public void setFelixAutoStart1(String felixAutoStart1) {
		this.felixAutoStart1 = felixAutoStart1;
	}

	public String getFelixAutoStart2() {
		return felixAutoStart2;
	}

	public void setFelixAutoStart2(String felixAutoStart2) {
		this.felixAutoStart2 = felixAutoStart2;
	}

	public String getFelixAutoStart3() {
		return felixAutoStart3;
	}

	public void setFelixAutoStart3(String felixAutoStart3) {
		this.felixAutoStart3 = felixAutoStart3;
	}

	public String getFelixAutoStart5() {
		return felixAutoStart5;
	}

	public void setFelixAutoStart5(String felixAutoStart5) {
		this.felixAutoStart5 = felixAutoStart5;
	}

	public String getFelixAutoStart7() {
		return felixAutoStart7;
	}

	public void setFelixAutoStart7(String felixAutoStart7) {
		this.felixAutoStart7 = felixAutoStart7;
	}

	public String getFelixAutoStart10() {
		return felixAutoStart10;
	}

	public void setFelixAutoStart10(String felixAutoStart10) {
		this.felixAutoStart10 = felixAutoStart10;
	}

	public String getFelixAutoStart12() {
		return felixAutoStart12;
	}

	public void setFelixAutoStart12(String felixAutoStart12) {
		this.felixAutoStart12 = felixAutoStart12;
	}

	public String getFelixAutoStart15() {
		return felixAutoStart15;
	}

	public void setFelixAutoStart15(String felixAutoStart15) {
		this.felixAutoStart15 = felixAutoStart15;
	}

	public String getFelixAutoInstall23() {
		return felixAutoInstall23;
	}

	public void setFelixAutoInstall23(String felixAutoInstall23) {
		this.felixAutoInstall23 = felixAutoInstall23;
	}

	public String getFelixAutoStart30() {
		return felixAutoStart30;
	}

	public void setFelixAutoStart30(String felixAutoStart30) {
		this.felixAutoStart30 = felixAutoStart30;
	}

	public String getFelixAutoStart35() {
		return felixAutoStart35;
	}

	public void setFelixAutoStart35(String felixAutoStart35) {
		this.felixAutoStart35 = felixAutoStart35;
	}

	public String getFelixAutoStart40() {
		return felixAutoStart40;
	}

	public void setFelixAutoStart40(String felixAutoStart40) {
		this.felixAutoStart40 = felixAutoStart40;
	}

	public String getFelixAutoStart60() {
		return felixAutoStart60;
	}

	public void setFelixAutoStart60(String felixAutoStart60) {
		this.felixAutoStart60 = felixAutoStart60;
	}

	public String getFelixAutoStart70() {
		return felixAutoStart70;
	}

	public void setFelixAutoStart70(String felixAutoStart70) {
		this.felixAutoStart70 = felixAutoStart70;
	}

	public String getFelixAutoStart75() {
		return felixAutoStart75;
	}

	public void setFelixAutoStart75(String felixAutoStart75) {
		this.felixAutoStart75 = felixAutoStart75;
	}

	public String getFelixAutoStart85() {
		return felixAutoStart85;
	}

	public void setFelixAutoStart85(String felixAutoStart85) {
		this.felixAutoStart85 = felixAutoStart85;
	}

	public String getFelixAutoInstall86() {
		return felixAutoInstall86;
	}

	public void setFelixAutoInstall86(String felixAutoInstall86) {
		this.felixAutoInstall86 = felixAutoInstall86;
	}

	public String getFelixAutoStart100() {
		return felixAutoStart100;
	}

	public void setFelixAutoStart100(String felixAutoStart100) {
		this.felixAutoStart100 = felixAutoStart100;
	}

	public String getFelixAutoStart110() {
		return felixAutoStart110;
	}

	public void setFelixAutoStart110(String felixAutoStart110) {
		this.felixAutoStart110 = felixAutoStart110;
	}

	public String getWeasisThemeMacosx() {
		return weasisThemeMacosx;
	}

	public void setWeasisThemeMacosx(String weasisThemeMacosx) {
		this.weasisThemeMacosx = weasisThemeMacosx;
	}

	public String getWeasisTheme() {
		return weasisTheme;
	}

	public void setWeasisTheme(String weasisTheme) {
		this.weasisTheme = weasisTheme;
	}

	public String getWeasisAcquireMetaGlobalDisplay() {
		return weasisAcquireMetaGlobalDisplay;
	}

	public void setWeasisAcquireMetaGlobalDisplay(String weasisAcquireMetaGlobalDisplay) {
		this.weasisAcquireMetaGlobalDisplay = weasisAcquireMetaGlobalDisplay;
	}

	public String getWeasisAcquireMetaGlobalEdit() {
		return weasisAcquireMetaGlobalEdit;
	}

	public void setWeasisAcquireMetaGlobalEdit(String weasisAcquireMetaGlobalEdit) {
		this.weasisAcquireMetaGlobalEdit = weasisAcquireMetaGlobalEdit;
	}

	public String getWeasisAcquireMetaGlobalRequired() {
		return weasisAcquireMetaGlobalRequired;
	}

	public void setWeasisAcquireMetaGlobalRequired(String weasisAcquireMetaGlobalRequired) {
		this.weasisAcquireMetaGlobalRequired = weasisAcquireMetaGlobalRequired;
	}

	public String getWeasisAcquireMetaSeriesDisplay() {
		return weasisAcquireMetaSeriesDisplay;
	}

	public void setWeasisAcquireMetaSeriesDisplay(String weasisAcquireMetaSeriesDisplay) {
		this.weasisAcquireMetaSeriesDisplay = weasisAcquireMetaSeriesDisplay;
	}

	public String getWeasisAcquireMetaSeriesEdit() {
		return weasisAcquireMetaSeriesEdit;
	}

	public void setWeasisAcquireMetaSeriesEdit(String weasisAcquireMetaSeriesEdit) {
		this.weasisAcquireMetaSeriesEdit = weasisAcquireMetaSeriesEdit;
	}

	public String getWeasisAcquireMetaImageDisplay() {
		return weasisAcquireMetaImageDisplay;
	}

	public void setWeasisAcquireMetaImageDisplay(String weasisAcquireMetaImageDisplay) {
		this.weasisAcquireMetaImageDisplay = weasisAcquireMetaImageDisplay;
	}

	public String getWeasisAcquireMetaImageEdit() {
		return weasisAcquireMetaImageEdit;
	}

	public void setWeasisAcquireMetaImageEdit(String weasisAcquireMetaImageEdit) {
		this.weasisAcquireMetaImageEdit = weasisAcquireMetaImageEdit;
	}

	public String getWeasisAcquireMetaImageRequired() {
		return weasisAcquireMetaImageRequired;
	}

	public void setWeasisAcquireMetaImageRequired(String weasisAcquireMetaImageRequired) {
		this.weasisAcquireMetaImageRequired = weasisAcquireMetaImageRequired;
	}

	public String getWeasisShowDisclaimer() {
		return weasisShowDisclaimer;
	}

	public void setWeasisShowDisclaimer(String weasisShowDisclaimer) {
		this.weasisShowDisclaimer = weasisShowDisclaimer;
	}

	public String getWeasisBaseViewer2dAllRotationtoolbarEnable() {
		return weasisBaseViewer2dAllRotationtoolbarEnable;
	}

	public void setWeasisBaseViewer2dAllRotationtoolbarEnable(String weasisBaseViewer2dAllRotationtoolbarEnable) {
		this.weasisBaseViewer2dAllRotationtoolbarEnable = weasisBaseViewer2dAllRotationtoolbarEnable;
	}

	public String getWeasisBaseViewer2dAllImporttoolbarEnable() {
		return weasisBaseViewer2dAllImporttoolbarEnable;
	}

	public void setWeasisBaseViewer2dAllImporttoolbarEnable(String weasisBaseViewer2dAllImporttoolbarEnable) {
		this.weasisBaseViewer2dAllImporttoolbarEnable = weasisBaseViewer2dAllImporttoolbarEnable;
	}

	public String getWeasisBaseViewer2dAllMinitoolEnable() {
		return weasisBaseViewer2dAllMinitoolEnable;
	}

	public void setWeasisBaseViewer2dAllMinitoolEnable(String weasisBaseViewer2dAllMinitoolEnable) {
		this.weasisBaseViewer2dAllMinitoolEnable = weasisBaseViewer2dAllMinitoolEnable;
	}

	public String getWeasisBaseViewer2dAllImagetoolEnable() {
		return weasisBaseViewer2dAllImagetoolEnable;
	}

	public void setWeasisBaseViewer2dAllImagetoolEnable(String weasisBaseViewer2dAllImagetoolEnable) {
		this.weasisBaseViewer2dAllImagetoolEnable = weasisBaseViewer2dAllImagetoolEnable;
	}

	public String getWeasisBaseViewer2dAllMeasuretoolEnable() {
		return weasisBaseViewer2dAllMeasuretoolEnable;
	}

	public void setWeasisBaseViewer2dAllMeasuretoolEnable(String weasisBaseViewer2dAllMeasuretoolEnable) {
		this.weasisBaseViewer2dAllMeasuretoolEnable = weasisBaseViewer2dAllMeasuretoolEnable;
	}

	public String getWeasisToolbarMouseLeft() {
		return weasisToolbarMouseLeft;
	}

	public void setWeasisToolbarMouseLeft(String weasisToolbarMouseLeft) {
		this.weasisToolbarMouseLeft = weasisToolbarMouseLeft;
	}

	public String getWeasisToolbarMouseMiddle() {
		return weasisToolbarMouseMiddle;
	}

	public void setWeasisToolbarMouseMiddle(String weasisToolbarMouseMiddle) {
		this.weasisToolbarMouseMiddle = weasisToolbarMouseMiddle;
	}

	public String getWeasisToolbarMouseRight() {
		return weasisToolbarMouseRight;
	}

	public void setWeasisToolbarMouseRight(String weasisToolbarMouseRight) {
		this.weasisToolbarMouseRight = weasisToolbarMouseRight;
	}

	public String getWeasisToolbarMouseWheel() {
		return weasisToolbarMouseWheel;
	}

	public void setWeasisToolbarMouseWheel(String weasisToolbarMouseWheel) {
		this.weasisToolbarMouseWheel = weasisToolbarMouseWheel;
	}

	public String getWeasisToolbarSynchButton() {
		return weasisToolbarSynchButton;
	}

	public void setWeasisToolbarSynchButton(String weasisToolbarSynchButton) {
		this.weasisToolbarSynchButton = weasisToolbarSynchButton;
	}

	public String getOrgWeasisBaseExplorerDefaultExplorerFactory() {
		return orgWeasisBaseExplorerDefaultExplorerFactory;
	}

	public void setOrgWeasisBaseExplorerDefaultExplorerFactory(String orgWeasisBaseExplorerDefaultExplorerFactory) {
		this.orgWeasisBaseExplorerDefaultExplorerFactory = orgWeasisBaseExplorerDefaultExplorerFactory;
	}

	public String getOrgWeasisDicomExplorerDicomExplorerFactory() {
		return orgWeasisDicomExplorerDicomExplorerFactory;
	}

	public void setOrgWeasisDicomExplorerDicomExplorerFactory(String orgWeasisDicomExplorerDicomExplorerFactory) {
		this.orgWeasisDicomExplorerDicomExplorerFactory = orgWeasisDicomExplorerDicomExplorerFactory;
	}

	public String getOrgWeasisDicomExplorerPrefWadoPrefFactory() {
		return orgWeasisDicomExplorerPrefWadoPrefFactory;
	}

	public void setOrgWeasisDicomExplorerPrefWadoPrefFactory(String orgWeasisDicomExplorerPrefWadoPrefFactory) {
		this.orgWeasisDicomExplorerPrefWadoPrefFactory = orgWeasisDicomExplorerPrefWadoPrefFactory;
	}

	public String getOrgWeasisDicomExplorerPrefDownloadSeriesDownloadPrefFactory() {
		return orgWeasisDicomExplorerPrefDownloadSeriesDownloadPrefFactory;
	}

	public void setOrgWeasisDicomExplorerPrefDownloadSeriesDownloadPrefFactory(
			String orgWeasisDicomExplorerPrefDownloadSeriesDownloadPrefFactory) {
		this.orgWeasisDicomExplorerPrefDownloadSeriesDownloadPrefFactory = orgWeasisDicomExplorerPrefDownloadSeriesDownloadPrefFactory;
	}

	public String getOrgWeasisDicomExplorerPrefNodeDicomNodePrefFactory() {
		return orgWeasisDicomExplorerPrefNodeDicomNodePrefFactory;
	}

	public void setOrgWeasisDicomExplorerPrefNodeDicomNodePrefFactory(
			String orgWeasisDicomExplorerPrefNodeDicomNodePrefFactory) {
		this.orgWeasisDicomExplorerPrefNodeDicomNodePrefFactory = orgWeasisDicomExplorerPrefNodeDicomNodePrefFactory;
	}

	public String getFelixAutoStart115() {
		return felixAutoStart115;
	}

	public void setFelixAutoStart115(String felixAutoStart115) {
		this.felixAutoStart115 = felixAutoStart115;
	}

	public String getFelixAutoStart120() {
		return felixAutoStart120;
	}

	public void setFelixAutoStart120(String felixAutoStart120) {
		this.felixAutoStart120 = felixAutoStart120;
	}

	public String getFelixAutoInstall121() {
		return felixAutoInstall121;
	}

	public void setFelixAutoInstall121(String felixAutoInstall121) {
		this.felixAutoInstall121 = felixAutoInstall121;
	}

	public String getFelixAutoStart45() {
		return felixAutoStart45;
	}

	public void setFelixAutoStart45(String felixAutoStart45) {
		this.felixAutoStart45 = felixAutoStart45;
	}

	public String getWeasisAcquireMetaSeriesRequired() {
		return weasisAcquireMetaSeriesRequired;
	}

	public void setWeasisAcquireMetaSeriesRequired(String weasisAcquireMetaSeriesRequired) {
		this.weasisAcquireMetaSeriesRequired = weasisAcquireMetaSeriesRequired;
	}

	public String getWeasisToolbarLayoutButton() {
		return weasisToolbarLayoutButton;
	}

	public void setWeasisToolbarLayoutButton(String weasisToolbarLayoutButton) {
		this.weasisToolbarLayoutButton = weasisToolbarLayoutButton;
	}

	public String getOrgWeasisDicomExplorerMimeSystemAppFactory() {
		return orgWeasisDicomExplorerMimeSystemAppFactory;
	}

	public void setOrgWeasisDicomExplorerMimeSystemAppFactory(String orgWeasisDicomExplorerMimeSystemAppFactory) {
		this.orgWeasisDicomExplorerMimeSystemAppFactory = orgWeasisDicomExplorerMimeSystemAppFactory;
	}

	/**
	 * Copy default properties
	 * @param defaultOverrideConfig
	 */
	public void replaceNullPropertiesByDefault(OverrideConfigEntity defaultOverrideConfig) {
		if (defaultOverrideConfig != null) {
			frameworkSystemPackagesExtraBasic = frameworkSystemPackagesExtraBasic == null
					? defaultOverrideConfig.getFrameworkSystemPackagesExtraBasic() : frameworkSystemPackagesExtraBasic;
			weasisDicomViewer2dAllRotationToolbarVisible = weasisDicomViewer2dAllRotationToolbarVisible == null
					? defaultOverrideConfig.getWeasisDicomViewer2dAllRotationToolbarVisible()
					: weasisDicomViewer2dAllRotationToolbarVisible;
			jpegLossyRgbManufacturerList = jpegLossyRgbManufacturerList == null
					? defaultOverrideConfig.getJpegLossyRgbManufacturerList() : jpegLossyRgbManufacturerList;
			weasisName = weasisName == null ? defaultOverrideConfig.getWeasisName() : weasisName;
			weasisVersion = weasisVersion == null ? defaultOverrideConfig.getWeasisVersion() : weasisVersion;
			weasisProfile = weasisProfile == null ? defaultOverrideConfig.getWeasisProfile() : weasisProfile;
			weasisAet = weasisAet == null ? defaultOverrideConfig.getWeasisAet() : weasisAet;
			weasisReleaseNotes = weasisReleaseNotes == null ? defaultOverrideConfig.getWeasisReleaseNotes()
					: weasisReleaseNotes;
			weasisCopyrights = weasisCopyrights == null ? defaultOverrideConfig.getWeasisCopyrights()
					: weasisCopyrights;
			weasisUpdateRelease = weasisUpdateRelease == null ? defaultOverrideConfig.getWeasisUpdateRelease()
					: weasisUpdateRelease;
			weasisMainUi = weasisMainUi == null ? defaultOverrideConfig.getWeasisMainUi() : weasisMainUi;
			weasisResourcesUrl = weasisResourcesUrl == null ? defaultOverrideConfig.getWeasisResourcesUrl()
					: weasisResourcesUrl;
			weasisHelpOnline = weasisHelpOnline == null ? defaultOverrideConfig.getWeasisHelpOnline()
					: weasisHelpOnline;
			weasisHelpShortcuts = weasisHelpShortcuts == null ? defaultOverrideConfig.getWeasisHelpShortcuts()
					: weasisHelpShortcuts;
			weasisLookMacosx = weasisLookMacosx == null ? defaultOverrideConfig.getWeasisLookMacosx()
					: weasisLookMacosx;
			weasisLook = weasisLook == null ? defaultOverrideConfig.getWeasisLook() : weasisLook;
			weasisContextmenuLutShape = weasisContextmenuLutShape == null
					? defaultOverrideConfig.getWeasisContextmenuLutShape() : weasisContextmenuLutShape;
			weasisContextmenuLut = weasisContextmenuLut == null ? defaultOverrideConfig.getWeasisContextmenuLut()
					: weasisContextmenuLut;
			weasisContextmenuFilter = weasisContextmenuFilter == null
					? defaultOverrideConfig.getWeasisContextmenuFilter() : weasisContextmenuFilter;
			weasisMinNativeVersion = weasisMinNativeVersion == null ? defaultOverrideConfig.getWeasisMinNativeVersion()
					: weasisMinNativeVersion;
			weasisCleanPreviousVersion = weasisCleanPreviousVersion == null
					? defaultOverrideConfig.getWeasisCleanPreviousVersion() : weasisCleanPreviousVersion;
			weasisPortableDicomDirectory = weasisPortableDicomDirectory == null
					? defaultOverrideConfig.getWeasisPortableDicomDirectory() : weasisPortableDicomDirectory;
			weasisAllCinetoolbarVisible = weasisAllCinetoolbarVisible == null
					? defaultOverrideConfig.getWeasisAllCinetoolbarVisible() : weasisAllCinetoolbarVisible;
			weasisAllKeyobjecttoolbarVisible = weasisAllKeyobjecttoolbarVisible == null
					? defaultOverrideConfig.getWeasisAllKeyobjecttoolbarVisible() : weasisAllKeyobjecttoolbarVisible;
			orgOsgiFrameworkSystemPackagesExtra = orgOsgiFrameworkSystemPackagesExtra == null
					? defaultOverrideConfig.getOrgOsgiFrameworkSystemPackagesExtra()
					: orgOsgiFrameworkSystemPackagesExtra;
			orgOsgiFrameworkStorage = orgOsgiFrameworkStorage == null
					? defaultOverrideConfig.getOrgOsgiFrameworkStorage() : orgOsgiFrameworkStorage;
			orgOsgiFrameworkStorageClean = orgOsgiFrameworkStorageClean == null
					? defaultOverrideConfig.getOrgOsgiFrameworkStorageClean() : orgOsgiFrameworkStorageClean;
			orgOsgiFrameworkStartLevelBeginning = orgOsgiFrameworkStartLevelBeginning == null
					? defaultOverrideConfig.getOrgOsgiFrameworkStartLevelBeginning()
					: orgOsgiFrameworkStartLevelBeginning;
			orgApacheSlingCommonsLogLevel = orgApacheSlingCommonsLogLevel == null
					? defaultOverrideConfig.getOrgApacheSlingCommonsLogLevel() : orgApacheSlingCommonsLogLevel;
			felixStartlevelBundle = felixStartlevelBundle == null ? defaultOverrideConfig.getFelixStartlevelBundle()
					: felixStartlevelBundle;
			felixNativeProcessorAliasArmLe = felixNativeProcessorAliasArmLe == null
					? defaultOverrideConfig.getFelixNativeProcessorAliasArmLe() : felixNativeProcessorAliasArmLe;
			felixLogLevel = felixLogLevel == null ? defaultOverrideConfig.getFelixLogLevel() : felixLogLevel;
			felixCacheRootDir = felixCacheRootDir == null ? defaultOverrideConfig.getFelixCacheRootDir()
					: felixCacheRootDir;
			felixAutoStart1 = felixAutoStart1 == null ? defaultOverrideConfig.getFelixAutoStart1() : felixAutoStart1;
			felixAutoStart2 = felixAutoStart2 == null ? defaultOverrideConfig.getFelixAutoStart2() : felixAutoStart2;
			felixAutoStart3 = felixAutoStart3 == null ? defaultOverrideConfig.getFelixAutoStart3() : felixAutoStart3;
			felixAutoStart5 = felixAutoStart5 == null ? defaultOverrideConfig.getFelixAutoStart5() : felixAutoStart5;
			felixAutoStart7 = felixAutoStart7 == null ? defaultOverrideConfig.getFelixAutoStart7() : felixAutoStart7;
			felixAutoStart10 = felixAutoStart10 == null ? defaultOverrideConfig.getFelixAutoStart10()
					: felixAutoStart10;
			felixAutoStart12 = felixAutoStart12 == null ? defaultOverrideConfig.getFelixAutoStart12()
					: felixAutoStart12;
			felixAutoStart15 = felixAutoStart15 == null ? defaultOverrideConfig.getFelixAutoStart15()
					: felixAutoStart15;
			felixAutoInstall23 = felixAutoInstall23 == null ? defaultOverrideConfig.getFelixAutoInstall23()
					: felixAutoInstall23;
			felixAutoStart30 = felixAutoStart30 == null ? defaultOverrideConfig.getFelixAutoStart30()
					: felixAutoStart30;
			felixAutoStart35 = felixAutoStart35 == null ? defaultOverrideConfig.getFelixAutoStart35()
					: felixAutoStart35;
			felixAutoStart40 = felixAutoStart40 == null ? defaultOverrideConfig.getFelixAutoStart40()
					: felixAutoStart40;
			felixAutoStart60 = felixAutoStart60 == null ? defaultOverrideConfig.getFelixAutoStart60()
					: felixAutoStart60;
			felixAutoStart70 = felixAutoStart70 == null ? defaultOverrideConfig.getFelixAutoStart70()
					: felixAutoStart70;
			felixAutoStart75 = felixAutoStart75 == null ? defaultOverrideConfig.getFelixAutoStart75()
					: felixAutoStart75;
			felixAutoStart85 = felixAutoStart85 == null ? defaultOverrideConfig.getFelixAutoStart85()
					: felixAutoStart85;
			felixAutoInstall86 = felixAutoInstall86 == null ? defaultOverrideConfig.getFelixAutoInstall86()
					: felixAutoInstall86;
			felixAutoStart100 = felixAutoStart100 == null ? defaultOverrideConfig.getFelixAutoStart100()
					: felixAutoStart100;
			felixAutoStart110 = felixAutoStart110 == null ? defaultOverrideConfig.getFelixAutoStart110()
					: felixAutoStart110;
			felixAutoStart115 = felixAutoStart115 == null ? defaultOverrideConfig.getFelixAutoStart115()
					: felixAutoStart115;
			felixAutoStart120 = felixAutoStart120 == null ? defaultOverrideConfig.getFelixAutoStart120()
					: felixAutoStart120;
			felixAutoInstall121 = felixAutoInstall121 == null ? defaultOverrideConfig.getFelixAutoInstall121()
					: felixAutoInstall121;
			felixAutoStart45 = felixAutoStart45 == null ? defaultOverrideConfig.getFelixAutoStart45()
					: felixAutoStart45;
			weasisThemeMacosx = weasisThemeMacosx == null ? defaultOverrideConfig.getWeasisThemeMacosx()
					: weasisThemeMacosx;
			weasisTheme = weasisTheme == null ? defaultOverrideConfig.getWeasisTheme() : weasisTheme;
			weasisAcquireMetaGlobalDisplay = weasisAcquireMetaGlobalDisplay == null
					? defaultOverrideConfig.getWeasisAcquireMetaGlobalDisplay() : weasisAcquireMetaGlobalDisplay;
			weasisAcquireMetaGlobalEdit = weasisAcquireMetaGlobalEdit == null
					? defaultOverrideConfig.getWeasisAcquireMetaGlobalEdit() : weasisAcquireMetaGlobalEdit;
			weasisAcquireMetaGlobalRequired = weasisAcquireMetaGlobalRequired == null
					? defaultOverrideConfig.getWeasisAcquireMetaGlobalRequired() : weasisAcquireMetaGlobalRequired;
			weasisAcquireMetaSeriesDisplay = weasisAcquireMetaSeriesDisplay == null
					? defaultOverrideConfig.getWeasisAcquireMetaSeriesDisplay() : weasisAcquireMetaSeriesDisplay;
			weasisAcquireMetaSeriesEdit = weasisAcquireMetaSeriesEdit == null
					? defaultOverrideConfig.getWeasisAcquireMetaSeriesEdit() : weasisAcquireMetaSeriesEdit;
			weasisAcquireMetaImageDisplay = weasisAcquireMetaImageDisplay == null
					? defaultOverrideConfig.getWeasisAcquireMetaImageDisplay() : weasisAcquireMetaImageDisplay;
			weasisAcquireMetaImageEdit = weasisAcquireMetaImageEdit == null
					? defaultOverrideConfig.getWeasisAcquireMetaImageEdit() : weasisAcquireMetaImageEdit;
			weasisAcquireMetaImageRequired = weasisAcquireMetaImageRequired == null
					? defaultOverrideConfig.getWeasisAcquireMetaImageRequired() : weasisAcquireMetaImageRequired;
			weasisShowDisclaimer = weasisShowDisclaimer == null ? defaultOverrideConfig.getWeasisShowDisclaimer()
					: weasisShowDisclaimer;
			weasisBaseViewer2dAllRotationtoolbarEnable = weasisBaseViewer2dAllRotationtoolbarEnable == null
					? defaultOverrideConfig.getWeasisBaseViewer2dAllRotationtoolbarEnable()
					: weasisBaseViewer2dAllRotationtoolbarEnable;
			weasisBaseViewer2dAllImporttoolbarEnable = weasisBaseViewer2dAllImporttoolbarEnable == null
					? defaultOverrideConfig.getWeasisBaseViewer2dAllImporttoolbarEnable()
					: weasisBaseViewer2dAllImporttoolbarEnable;
			weasisBaseViewer2dAllMinitoolEnable = weasisBaseViewer2dAllMinitoolEnable == null
					? defaultOverrideConfig.getWeasisBaseViewer2dAllMinitoolEnable()
					: weasisBaseViewer2dAllMinitoolEnable;
			weasisBaseViewer2dAllImagetoolEnable = weasisBaseViewer2dAllImagetoolEnable == null
					? defaultOverrideConfig.getWeasisBaseViewer2dAllImagetoolEnable()
					: weasisBaseViewer2dAllImagetoolEnable;
			weasisBaseViewer2dAllMeasuretoolEnable = weasisBaseViewer2dAllMeasuretoolEnable == null
					? defaultOverrideConfig.getWeasisBaseViewer2dAllMeasuretoolEnable()
					: weasisBaseViewer2dAllMeasuretoolEnable;
			weasisToolbarMouseLeft = weasisToolbarMouseLeft == null ? defaultOverrideConfig.getWeasisToolbarMouseLeft()
					: weasisToolbarMouseLeft;
			weasisToolbarMouseMiddle = weasisToolbarMouseMiddle == null
					? defaultOverrideConfig.getWeasisToolbarMouseMiddle() : weasisToolbarMouseMiddle;
			weasisToolbarMouseRight = weasisToolbarMouseRight == null
					? defaultOverrideConfig.getWeasisToolbarMouseRight() : weasisToolbarMouseRight;
			weasisToolbarMouseWheel = weasisToolbarMouseWheel == null
					? defaultOverrideConfig.getWeasisToolbarMouseWheel() : weasisToolbarMouseWheel;
			weasisToolbarSynchButton = weasisToolbarSynchButton == null
					? defaultOverrideConfig.getWeasisToolbarSynchButton() : weasisToolbarSynchButton;
			orgWeasisBaseExplorerDefaultExplorerFactory = orgWeasisBaseExplorerDefaultExplorerFactory == null
					? defaultOverrideConfig.getOrgWeasisBaseExplorerDefaultExplorerFactory()
					: orgWeasisBaseExplorerDefaultExplorerFactory;
			orgWeasisDicomExplorerDicomExplorerFactory = orgWeasisDicomExplorerDicomExplorerFactory == null
					? defaultOverrideConfig.getOrgWeasisDicomExplorerDicomExplorerFactory()
					: orgWeasisDicomExplorerDicomExplorerFactory;
			orgWeasisDicomExplorerPrefWadoPrefFactory = orgWeasisDicomExplorerPrefWadoPrefFactory == null
					? defaultOverrideConfig.getOrgWeasisDicomExplorerPrefWadoPrefFactory()
					: orgWeasisDicomExplorerPrefWadoPrefFactory;
			orgWeasisDicomExplorerPrefDownloadSeriesDownloadPrefFactory = orgWeasisDicomExplorerPrefDownloadSeriesDownloadPrefFactory == null
					? defaultOverrideConfig.getOrgWeasisDicomExplorerPrefDownloadSeriesDownloadPrefFactory()
					: orgWeasisDicomExplorerPrefDownloadSeriesDownloadPrefFactory;
			orgWeasisDicomExplorerPrefNodeDicomNodePrefFactory = orgWeasisDicomExplorerPrefNodeDicomNodePrefFactory == null
					? defaultOverrideConfig.getOrgWeasisDicomExplorerPrefNodeDicomNodePrefFactory()
					: orgWeasisDicomExplorerPrefNodeDicomNodePrefFactory;
			orgWeasisDicomExplorerMimeSystemAppFactory = orgWeasisDicomExplorerMimeSystemAppFactory == null
					? defaultOverrideConfig.getOrgWeasisDicomExplorerMimeSystemAppFactory()
					: orgWeasisDicomExplorerMimeSystemAppFactory;
			weasisToolbarLayoutButton = weasisToolbarLayoutButton == null
					? defaultOverrideConfig.getWeasisToolbarLayoutButton() : weasisToolbarLayoutButton;
			weasisAcquireMetaSeriesRequired = weasisAcquireMetaSeriesRequired == null
					? defaultOverrideConfig.getWeasisAcquireMetaSeriesRequired() : weasisAcquireMetaSeriesRequired;
		}
	}

	@Override
	public String toString() {
		return "OverrideConfigEntity{" + "packageVersion=" + packageVersion + ", launchConfig=" + launchConfig
				+ ", target=" + target + '}';
	}

}
