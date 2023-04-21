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

import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.enums.WeasisPropertyType;
import org.weasis.manager.front.components.UIUtil;

public class OverrideConfigGridItemDetail extends FormLayout {

	@Serial
	private static final long serialVersionUID = 735929040539022724L;

	// ============== Binder ==================
	private Binder<OverrideConfigEntity> binder;

	// ============== Tabs ==================
	private TabSheet tabSheet;

	// ============== Textfields ==================

	private List<TextField> allTextFieldsFromGridItemsDetails;

	// OverrideConfig
	// Weasis
	private TextField weasisName;

	private TextField weasisVersion;

	private TextField weasisProfile;

	private TextField weasisAet;

	private TextField weasisReleaseNotes;

	private TextField weasisCopyrights;

	private TextField weasisUpdateRelease;

	private TextField weasisMainUi;

	private TextField weasisResourcesUrl;

	private TextField weasisHelpOnline;

	private TextField weasisHelpShortcuts;

	private TextField weasisLookMacosx;

	private TextField weasisLook;

	private TextField weasisContextmenuLutShape;

	private TextField weasisContextmenuLut;

	private TextField weasisContextmenuFilter;

	private TextField weasisMinNativeVersion;

	private TextField weasisCleanPreviousVersion;

	private TextField weasisPortableDicomDirectory;

	private TextField weasisAllCinetoolbarVisible;

	private TextField weasisAllKeyobjecttoolbarVisible;

	private TextField weasisDicomViewer2dAllRotationToolbarVisible;

	// Org
	private TextField orgOsgiFrameworkSystemPackagesExtra;

	private TextField orgOsgiFrameworkStorage;

	private TextField orgOsgiFrameworkStorageClean;

	private TextField orgOsgiFrameworkStartLevelBeginning;

	private TextField orgApacheSlingCommonsLogLevel;

	// Felix
	private TextField felixStartlevelBundle;

	private TextField felixNativeProcessorAliasArmLe;

	private TextField felixLogLevel;

	private TextField felixCacheRootDir;

	private TextField felixAutoStart1;

	private TextField felixAutoStart2;

	private TextField felixAutoStart3;

	private TextField felixAutoStart5;

	private TextField felixAutoStart7;

	private TextField felixAutoStart10;

	private TextField felixAutoStart12;

	private TextField felixAutoStart15;

	private TextField felixAutoStart30;

	private TextField felixAutoStart35;

	private TextField felixAutoStart40;

	private TextField felixAutoStart60;

	private TextField felixAutoStart70;

	private TextField felixAutoStart75;

	private TextField felixAutoStart85;

	private TextField felixAutoStart100;

	private TextField felixAutoStart110;

	private TextField felixAutoInstall23;

	private TextField felixAutoInstall86;

	// Framework
	private TextField frameworkSystemPackagesExtraBasic;

	// JPEG
	private TextField jpegLossyRgbManufacturerList;

	/**
	 * Constructor
	 */
	public OverrideConfigGridItemDetail() {
		binder = new Binder<>(OverrideConfigEntity.class);
		allTextFieldsFromGridItemsDetails = new ArrayList<>();
		tabSheet = new TabSheet();
		add(tabSheet);
		initTextFields();
		binder.bindInstanceFields(this);
	}

	/**
	 * Build TextFields
	 */
	private void initTextFields() {
		// Weasis
		initTextFieldsWeasis();
		// Org
		initTextFieldsOrg();
		// Felix
		initTextFieldsFelix();
		// Framework
		initTextFieldsFramework();
		// Jpeg
		initTextFieldsJpeg();

		// Event on textfields
		allTextFieldsFromGridItemsDetails.forEach(field -> {
			// Set read only by default
			field.setReadOnly(true);
			// Handle event double click on textfields: set them editable
			field.getElement().addEventListener("dblclick", event -> field.setReadOnly(false));
		});
	}

	/**
	 * Build Jpeg textfields
	 */
	private void initTextFieldsJpeg() {
		jpegLossyRgbManufacturerList = new TextField(WeasisPropertyType.JPEG_LOSSY_RGB_MANUFACTURER_LIST.getCode());
		allTextFieldsFromGridItemsDetails.add(jpegLossyRgbManufacturerList);
		UIUtil.setTooltip(jpegLossyRgbManufacturerList,
				WeasisPropertyType.JPEG_LOSSY_RGB_MANUFACTURER_LIST.getDescription());
	}

	/**
	 * Build Framework Textfields
	 */
	private void initTextFieldsFramework() {
		frameworkSystemPackagesExtraBasic = new TextField(
				WeasisPropertyType.FRAMEWORK_SYSTEM_PACKAGES_EXTRA_BASIC.getCode());
		allTextFieldsFromGridItemsDetails.add(frameworkSystemPackagesExtraBasic);
		UIUtil.setTooltip(frameworkSystemPackagesExtraBasic,
				WeasisPropertyType.FRAMEWORK_SYSTEM_PACKAGES_EXTRA_BASIC.getDescription());
	}

	/**
	 * Build Felix Textfields
	 */
	private void initTextFieldsFelix() {
		initTextFieldsFelixCreateTextFields();
		initTextFieldsFelixAddInListOfAllTextfields();
		initTextFieldsFelixAddToolTips();
	}

	/**
	 * Add tool tips for Felix textfields
	 */
	private void initTextFieldsFelixAddToolTips() {
		UIUtil.setTooltip(felixStartlevelBundle, WeasisPropertyType.FELIX_START_LEVEL_BUNDLE.getDescription());
		UIUtil.setTooltip(felixNativeProcessorAliasArmLe,
				WeasisPropertyType.FELIX_NATIVE_PROCESSOR_ALIAS_ARM_LE.getDescription());
		UIUtil.setTooltip(felixLogLevel, WeasisPropertyType.FELIX_LOG_LEVEL.getDescription());
		UIUtil.setTooltip(felixCacheRootDir, WeasisPropertyType.FELIX_CACHE_ROOT_DIR.getDescription());
		UIUtil.setTooltip(felixAutoStart1, WeasisPropertyType.FELIX_AUTO_START_1.getDescription());
		UIUtil.setTooltip(felixAutoStart2, WeasisPropertyType.FELIX_AUTO_START_2.getDescription());
		UIUtil.setTooltip(felixAutoStart3, WeasisPropertyType.FELIX_AUTO_START_3.getDescription());
		UIUtil.setTooltip(felixAutoStart5, WeasisPropertyType.FELIX_AUTO_START_5.getDescription());
		UIUtil.setTooltip(felixAutoStart7, WeasisPropertyType.FELIX_AUTO_START_7.getDescription());
		UIUtil.setTooltip(felixAutoStart10, WeasisPropertyType.FELIX_AUTO_START_10.getDescription());
		UIUtil.setTooltip(felixAutoStart12, WeasisPropertyType.FELIX_AUTO_START_12.getDescription());
		UIUtil.setTooltip(felixAutoStart15, WeasisPropertyType.FELIX_AUTO_START_15.getDescription());
		UIUtil.setTooltip(felixAutoStart30, WeasisPropertyType.FELIX_AUTO_START_30.getDescription());
		UIUtil.setTooltip(felixAutoStart35, WeasisPropertyType.FELIX_AUTO_START_35.getDescription());
		UIUtil.setTooltip(felixAutoStart40, WeasisPropertyType.FELIX_AUTO_START_40.getDescription());
		UIUtil.setTooltip(felixAutoStart60, WeasisPropertyType.FELIX_AUTO_START_60.getDescription());
		UIUtil.setTooltip(felixAutoStart70, WeasisPropertyType.FELIX_AUTO_START_70.getDescription());
		UIUtil.setTooltip(felixAutoStart75, WeasisPropertyType.FELIX_AUTO_START_75.getDescription());
		UIUtil.setTooltip(felixAutoStart85, WeasisPropertyType.FELIX_AUTO_START_85.getDescription());
		UIUtil.setTooltip(felixAutoStart100, WeasisPropertyType.FELIX_AUTO_START_100.getDescription());
		UIUtil.setTooltip(felixAutoStart110, WeasisPropertyType.FELIX_AUTO_START_110.getDescription());
		UIUtil.setTooltip(felixAutoInstall23, WeasisPropertyType.FELIX_AUTO_INSTALL_23.getDescription());
		UIUtil.setTooltip(felixAutoInstall86, WeasisPropertyType.FELIX_AUTO_INSTALL_86.getDescription());
	}

	/**
	 * Add felix textfields in the list of all textfields
	 */
	private void initTextFieldsFelixAddInListOfAllTextfields() {
		allTextFieldsFromGridItemsDetails.add(felixStartlevelBundle);
		allTextFieldsFromGridItemsDetails.add(felixNativeProcessorAliasArmLe);
		allTextFieldsFromGridItemsDetails.add(felixLogLevel);
		allTextFieldsFromGridItemsDetails.add(felixCacheRootDir);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart1);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart2);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart3);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart5);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart7);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart10);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart12);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart15);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart30);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart35);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart40);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart60);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart70);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart75);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart85);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart100);
		allTextFieldsFromGridItemsDetails.add(felixAutoStart110);
		allTextFieldsFromGridItemsDetails.add(felixAutoInstall23);
		allTextFieldsFromGridItemsDetails.add(felixAutoInstall86);
	}

	/**
	 * Create Felix textfields
	 */
	private void initTextFieldsFelixCreateTextFields() {
		felixStartlevelBundle = new TextField(WeasisPropertyType.FELIX_START_LEVEL_BUNDLE.getCode());
		felixNativeProcessorAliasArmLe = new TextField(
				WeasisPropertyType.FELIX_NATIVE_PROCESSOR_ALIAS_ARM_LE.getCode());
		felixLogLevel = new TextField(WeasisPropertyType.FELIX_LOG_LEVEL.getCode());
		felixCacheRootDir = new TextField(WeasisPropertyType.FELIX_CACHE_ROOT_DIR.getCode());
		felixAutoStart1 = new TextField(WeasisPropertyType.FELIX_AUTO_START_1.getCode());
		felixAutoStart2 = new TextField(WeasisPropertyType.FELIX_AUTO_START_2.getCode());
		felixAutoStart3 = new TextField(WeasisPropertyType.FELIX_AUTO_START_3.getCode());
		felixAutoStart5 = new TextField(WeasisPropertyType.FELIX_AUTO_START_5.getCode());
		felixAutoStart7 = new TextField(WeasisPropertyType.FELIX_AUTO_START_7.getCode());
		felixAutoStart10 = new TextField(WeasisPropertyType.FELIX_AUTO_START_10.getCode());
		felixAutoStart12 = new TextField(WeasisPropertyType.FELIX_AUTO_START_12.getCode());
		felixAutoStart15 = new TextField(WeasisPropertyType.FELIX_AUTO_START_15.getCode());
		felixAutoStart30 = new TextField(WeasisPropertyType.FELIX_AUTO_START_30.getCode());
		felixAutoStart35 = new TextField(WeasisPropertyType.FELIX_AUTO_START_35.getCode());
		felixAutoStart40 = new TextField(WeasisPropertyType.FELIX_AUTO_START_40.getCode());
		felixAutoStart60 = new TextField(WeasisPropertyType.FELIX_AUTO_START_60.getCode());
		felixAutoStart70 = new TextField(WeasisPropertyType.FELIX_AUTO_START_70.getCode());
		felixAutoStart75 = new TextField(WeasisPropertyType.FELIX_AUTO_START_75.getCode());
		felixAutoStart85 = new TextField(WeasisPropertyType.FELIX_AUTO_START_85.getCode());
		felixAutoStart100 = new TextField(WeasisPropertyType.FELIX_AUTO_START_100.getCode());
		felixAutoStart110 = new TextField(WeasisPropertyType.FELIX_AUTO_START_110.getCode());
		felixAutoInstall23 = new TextField(WeasisPropertyType.FELIX_AUTO_INSTALL_23.getCode());
		felixAutoInstall86 = new TextField(WeasisPropertyType.FELIX_AUTO_INSTALL_86.getCode());
	}

	/**
	 * Build Org Textfields
	 */
	private void initTextFieldsOrg() {
		initTextFieldsOrgCreateTextFields();
		initTextFieldsOrgAddInListOfAllTextfields();
		initTextFieldsOrgAddToolTips();
	}

	/**
	 * Add tool tips for Org textfields
	 */
	private void initTextFieldsOrgAddToolTips() {
		UIUtil.setTooltip(orgOsgiFrameworkSystemPackagesExtra,
				WeasisPropertyType.ORG_OSGI_FRAMEWORK_SYSTEM_PACKAGE_EXTRA.getDescription());
		UIUtil.setTooltip(orgOsgiFrameworkStorage, WeasisPropertyType.ORG_OSGI_FRAMEWORK_STORAGE.getDescription());
		UIUtil.setTooltip(orgOsgiFrameworkStorageClean,
				WeasisPropertyType.ORG_OSGI_FRAMEWORK_STORAGE_CLEAN.getDescription());
		UIUtil.setTooltip(orgOsgiFrameworkStartLevelBeginning,
				WeasisPropertyType.ORG_OSGI_FRAMEWORK_START_LEVEL_BEGINNING.getDescription());
		UIUtil.setTooltip(orgApacheSlingCommonsLogLevel,
				WeasisPropertyType.ORG_APACHE_SLING_COMMONS_LOG_LEVEL.getDescription());

	}

	/**
	 * Add org textfields in the list of all textfields
	 */
	private void initTextFieldsOrgAddInListOfAllTextfields() {
		allTextFieldsFromGridItemsDetails.add(orgOsgiFrameworkSystemPackagesExtra);
		allTextFieldsFromGridItemsDetails.add(orgOsgiFrameworkStorage);
		allTextFieldsFromGridItemsDetails.add(orgOsgiFrameworkStorageClean);
		allTextFieldsFromGridItemsDetails.add(orgOsgiFrameworkStartLevelBeginning);
		allTextFieldsFromGridItemsDetails.add(orgApacheSlingCommonsLogLevel);
	}

	/**
	 * Create Org textfields
	 */
	private void initTextFieldsOrgCreateTextFields() {
		orgOsgiFrameworkSystemPackagesExtra = new TextField(
				WeasisPropertyType.ORG_OSGI_FRAMEWORK_SYSTEM_PACKAGE_EXTRA.getCode());
		orgOsgiFrameworkStorage = new TextField(WeasisPropertyType.ORG_OSGI_FRAMEWORK_STORAGE.getCode());
		orgOsgiFrameworkStorageClean = new TextField(WeasisPropertyType.ORG_OSGI_FRAMEWORK_STORAGE_CLEAN.getCode());
		orgOsgiFrameworkStartLevelBeginning = new TextField(
				WeasisPropertyType.ORG_OSGI_FRAMEWORK_START_LEVEL_BEGINNING.getCode());
		orgApacheSlingCommonsLogLevel = new TextField(WeasisPropertyType.ORG_APACHE_SLING_COMMONS_LOG_LEVEL.getCode());
	}

	/**
	 * Build Weasis Textfields
	 */
	private void initTextFieldsWeasis() {
		initTextFieldsWeasisCreateTextFields();
		initTextFieldsWeasisAddInListOfAllTextfields();
		initTextFieldsWeasisAddToolTips();
	}

	/**
	 * Create Weasis textfields
	 */
	private void initTextFieldsWeasisCreateTextFields() {
		weasisName = new TextField(WeasisPropertyType.WEASIS_NAME.getCode());
		weasisVersion = new TextField(WeasisPropertyType.WEASIS_VERSION.getCode());
		weasisProfile = new TextField(WeasisPropertyType.WEASIS_PROFILE.getCode());
		weasisAet = new TextField(WeasisPropertyType.WEASIS_AET.getCode());
		weasisReleaseNotes = new TextField(WeasisPropertyType.WEASIS_RELEASE_NOTES.getCode());
		weasisCopyrights = new TextField(WeasisPropertyType.WEASIS_COPYRIGHTS.getCode());
		weasisUpdateRelease = new TextField(WeasisPropertyType.WEASIS_UPDATE_RELEASE.getCode());
		weasisMainUi = new TextField(WeasisPropertyType.WEASIS_MAIN_UI.getCode());
		weasisResourcesUrl = new TextField(WeasisPropertyType.WEASIS_RESOURCES_URL.getCode());
		weasisHelpOnline = new TextField(WeasisPropertyType.WEASIS_HELP_ONLINE.getCode());
		weasisHelpShortcuts = new TextField(WeasisPropertyType.WEASIS_HELP_SHORTCUTS.getCode());
		weasisLookMacosx = new TextField(WeasisPropertyType.WEASIS_LOOK_MAC_OSX.getCode());
		weasisLook = new TextField(WeasisPropertyType.WEASIS_LOOK.getCode());
		weasisContextmenuLutShape = new TextField(WeasisPropertyType.WEASIS_CONTEXT_MENU_LUT_SHAPE.getCode());
		weasisContextmenuLut = new TextField(WeasisPropertyType.WEASIS_CONTEXT_MENU_LUT.getCode());
		weasisContextmenuFilter = new TextField(WeasisPropertyType.WEASIS_CONTEXT_MENU_FILTER.getCode());
		weasisMinNativeVersion = new TextField(WeasisPropertyType.WEASIS_MIN_NATIVE_VERSION.getCode());
		weasisCleanPreviousVersion = new TextField(WeasisPropertyType.WEASIS_CLEAN_PREVIOUS_VERSION.getCode());
		weasisPortableDicomDirectory = new TextField(WeasisPropertyType.WEASIS_PORTABLE_DICOM_DIRECTORY.getCode());
		weasisAllCinetoolbarVisible = new TextField(WeasisPropertyType.WEASIS_ALL_CINE_TOOLBAR_VISIBLE.getCode());
		weasisAllKeyobjecttoolbarVisible = new TextField(
				WeasisPropertyType.WEASIS_ALL_KEY_OBJECT_TOOLBAR_VISIBLE.getCode());
		weasisDicomViewer2dAllRotationToolbarVisible = new TextField(
				WeasisPropertyType.WEASIS_DICOM_VIEWER_2D_ALL_ROTATION_TOOLBAR_VISIBLE.getCode());
	}

	/**
	 * Add weasis textfields in the list of all textfields
	 */
	private void initTextFieldsWeasisAddInListOfAllTextfields() {
		allTextFieldsFromGridItemsDetails.add(weasisName);
		allTextFieldsFromGridItemsDetails.add(weasisVersion);
		allTextFieldsFromGridItemsDetails.add(weasisProfile);
		allTextFieldsFromGridItemsDetails.add(weasisAet);
		allTextFieldsFromGridItemsDetails.add(weasisReleaseNotes);
		allTextFieldsFromGridItemsDetails.add(weasisCopyrights);
		allTextFieldsFromGridItemsDetails.add(weasisUpdateRelease);
		allTextFieldsFromGridItemsDetails.add(weasisMainUi);
		allTextFieldsFromGridItemsDetails.add(weasisResourcesUrl);
		allTextFieldsFromGridItemsDetails.add(weasisHelpOnline);
		allTextFieldsFromGridItemsDetails.add(weasisHelpShortcuts);
		allTextFieldsFromGridItemsDetails.add(weasisLookMacosx);
		allTextFieldsFromGridItemsDetails.add(weasisLook);
		allTextFieldsFromGridItemsDetails.add(weasisContextmenuLutShape);
		allTextFieldsFromGridItemsDetails.add(weasisContextmenuLut);
		allTextFieldsFromGridItemsDetails.add(weasisContextmenuFilter);
		allTextFieldsFromGridItemsDetails.add(weasisMinNativeVersion);
		allTextFieldsFromGridItemsDetails.add(weasisCleanPreviousVersion);
		allTextFieldsFromGridItemsDetails.add(weasisPortableDicomDirectory);
		allTextFieldsFromGridItemsDetails.add(weasisAllCinetoolbarVisible);
		allTextFieldsFromGridItemsDetails.add(weasisAllKeyobjecttoolbarVisible);
		allTextFieldsFromGridItemsDetails.add(weasisDicomViewer2dAllRotationToolbarVisible);
	}

	/**
	 * Add tool tips for Weasis textfields
	 */
	private void initTextFieldsWeasisAddToolTips() {
		UIUtil.setTooltip(weasisName, WeasisPropertyType.WEASIS_NAME.getDescription());
		UIUtil.setTooltip(weasisVersion, WeasisPropertyType.WEASIS_VERSION.getDescription());
		UIUtil.setTooltip(weasisProfile, WeasisPropertyType.WEASIS_PROFILE.getDescription());
		UIUtil.setTooltip(weasisAet, WeasisPropertyType.WEASIS_AET.getDescription());
		UIUtil.setTooltip(weasisReleaseNotes, WeasisPropertyType.WEASIS_RELEASE_NOTES.getDescription());
		UIUtil.setTooltip(weasisCopyrights, WeasisPropertyType.WEASIS_COPYRIGHTS.getDescription());
		UIUtil.setTooltip(weasisUpdateRelease, WeasisPropertyType.WEASIS_UPDATE_RELEASE.getDescription());
		UIUtil.setTooltip(weasisMainUi, WeasisPropertyType.WEASIS_MAIN_UI.getDescription());
		UIUtil.setTooltip(weasisResourcesUrl, WeasisPropertyType.WEASIS_RESOURCES_URL.getDescription());
		UIUtil.setTooltip(weasisHelpOnline, WeasisPropertyType.WEASIS_HELP_ONLINE.getDescription());
		UIUtil.setTooltip(weasisHelpShortcuts, WeasisPropertyType.WEASIS_HELP_SHORTCUTS.getDescription());
		UIUtil.setTooltip(weasisLookMacosx, WeasisPropertyType.WEASIS_LOOK_MAC_OSX.getDescription());
		UIUtil.setTooltip(weasisLook, WeasisPropertyType.WEASIS_LOOK.getDescription());
		UIUtil.setTooltip(weasisContextmenuLutShape, WeasisPropertyType.WEASIS_CONTEXT_MENU_LUT_SHAPE.getDescription());
		UIUtil.setTooltip(weasisContextmenuLut, WeasisPropertyType.WEASIS_CONTEXT_MENU_LUT.getDescription());
		UIUtil.setTooltip(weasisContextmenuFilter, WeasisPropertyType.WEASIS_CONTEXT_MENU_FILTER.getDescription());
		UIUtil.setTooltip(weasisMinNativeVersion, WeasisPropertyType.WEASIS_MIN_NATIVE_VERSION.getDescription());
		UIUtil.setTooltip(weasisCleanPreviousVersion,
				WeasisPropertyType.WEASIS_CLEAN_PREVIOUS_VERSION.getDescription());
		UIUtil.setTooltip(weasisPortableDicomDirectory,
				WeasisPropertyType.WEASIS_PORTABLE_DICOM_DIRECTORY.getDescription());
		UIUtil.setTooltip(weasisAllCinetoolbarVisible,
				WeasisPropertyType.WEASIS_ALL_CINE_TOOLBAR_VISIBLE.getDescription());
		UIUtil.setTooltip(weasisAllKeyobjecttoolbarVisible,
				WeasisPropertyType.WEASIS_ALL_KEY_OBJECT_TOOLBAR_VISIBLE.getDescription());
		UIUtil.setTooltip(weasisDicomViewer2dAllRotationToolbarVisible,
				WeasisPropertyType.WEASIS_DICOM_VIEWER_2D_ALL_ROTATION_TOOLBAR_VISIBLE.getDescription());
	}

	/**
	 * Determine texfields to display
	 */
	private void determineTextFieldsDisplay() {
		// Handle tabSheet
		setResponsiveSteps(new ResponsiveStep("0", 1));
		remove(tabSheet);
		tabSheet = new TabSheet();
		tabSheet.setWidthFull();

		// Add layouts in tabsheet and add tabsheet in current formLayout
		tabSheet.add("Weasis", buildWeasisFormLayout());
		tabSheet.add("Org", buildOrgFormLayout());
		tabSheet.add("Felix", buildFelixFormLayout());
		tabSheet.add("Framework", buildFrameworkFormLayout());
		tabSheet.add("Jpeg", buildJpegFormLayout());
		// tabSheet.addThemeVariants(TabSheetVariant.LUMO_TABS_CENTERED);
		add(tabSheet);
	}

	/**
	 * Build Jpeg layout
	 * @return FormLayout built
	 */
	private FormLayout buildJpegFormLayout() {
		FormLayout jpegFormLayout = new FormLayout();
		jpegFormLayout.add(jpegLossyRgbManufacturerList);
		jpegFormLayout.setResponsiveSteps(new ResponsiveStep("0", 2));
		jpegFormLayout.setWidthFull();
		return jpegFormLayout;
	}

	/**
	 * Build Framework layout
	 * @return FormLayout built
	 */
	private FormLayout buildFrameworkFormLayout() {
		FormLayout frameworkFormLayout = new FormLayout();
		frameworkFormLayout.add(frameworkSystemPackagesExtraBasic);
		frameworkFormLayout.setResponsiveSteps(new ResponsiveStep("0", 2));
		frameworkFormLayout.setWidthFull();
		return frameworkFormLayout;
	}

	/**
	 * Build Felix layout
	 * @return FormLayout built
	 */
	private FormLayout buildFelixFormLayout() {
		FormLayout felixFormLayout = new FormLayout();
		felixFormLayout.add(felixStartlevelBundle, felixNativeProcessorAliasArmLe, felixLogLevel, felixCacheRootDir,
				felixAutoStart1, felixAutoStart2, felixAutoStart3, felixAutoStart5, felixAutoStart7, felixAutoStart10,
				felixAutoStart12, felixAutoStart15, felixAutoStart30, felixAutoStart35, felixAutoStart40,
				felixAutoStart60, felixAutoStart70, felixAutoStart75, felixAutoStart85, felixAutoStart100,
				felixAutoStart110, felixAutoInstall23, felixAutoInstall86);
		felixFormLayout.setResponsiveSteps(new ResponsiveStep("0", 2));
		felixFormLayout.setWidthFull();
		return felixFormLayout;
	}

	/**
	 * Build Org layout
	 * @return FormLayout built
	 */
	private FormLayout buildOrgFormLayout() {
		FormLayout orgFormLayout = new FormLayout();
		orgFormLayout.add(orgOsgiFrameworkSystemPackagesExtra, orgOsgiFrameworkStorage, orgOsgiFrameworkStorageClean,
				orgOsgiFrameworkStartLevelBeginning, orgApacheSlingCommonsLogLevel);
		orgFormLayout.setResponsiveSteps(new ResponsiveStep("0", 3));
		orgFormLayout.setWidthFull();
		return orgFormLayout;
	}

	/**
	 * Build Weasis layout
	 * @return FormLayout built
	 */
	private FormLayout buildWeasisFormLayout() {
		FormLayout weasisFormLayout = new FormLayout();
		weasisFormLayout.add(weasisName, weasisVersion, weasisProfile, weasisAet, weasisReleaseNotes, weasisCopyrights,
				weasisUpdateRelease, weasisMainUi, weasisResourcesUrl, weasisHelpOnline, weasisHelpShortcuts,
				weasisLookMacosx, weasisLook, weasisContextmenuLutShape, weasisContextmenuLut, weasisContextmenuFilter,
				weasisMinNativeVersion, weasisCleanPreviousVersion, weasisPortableDicomDirectory,
				weasisAllCinetoolbarVisible, weasisAllKeyobjecttoolbarVisible,
				weasisDicomViewer2dAllRotationToolbarVisible);
		weasisFormLayout.setResponsiveSteps(new ResponsiveStep("0", 4));
		weasisFormLayout.setWidthFull();
		return weasisFormLayout;

	}

	/**
	 * Determine textfields to display and set values
	 * @param overrideConfigEntity values to evaluate
	 */
	public void buildDetailsToDisplay(OverrideConfigEntity overrideConfigEntity) {
		determineTextFieldsDisplay();
		binder.setBean(overrideConfigEntity);
	}

	/**
	 * Check value is not null otherwise return empty string
	 * @param valueToEvaluate Value to evaluate
	 * @return if null empty string otherwise value
	 */
	private String checkStringNullValue(String valueToEvaluate) {
		return valueToEvaluate == null ? "" : valueToEvaluate;
	}

	/**
	 * Check value is not null otherwise return empty string
	 * @param valueToEvaluate Value to evaluate
	 * @return if null empty string otherwise value
	 */
	private String checkIntegerNullValue(Integer valueToEvaluate) {
		return valueToEvaluate == null ? "" : valueToEvaluate.toString();
	}

	public TextField getWeasisName() {
		return weasisName;
	}

	public void setWeasisName(TextField weasisName) {
		this.weasisName = weasisName;
	}

	public TextField getWeasisVersion() {
		return weasisVersion;
	}

	public void setWeasisVersion(TextField weasisVersion) {
		this.weasisVersion = weasisVersion;
	}

	public List<TextField> getAllTextFieldsFromGridItemsDetails() {
		return allTextFieldsFromGridItemsDetails;
	}

	public void setAllTextFieldsFromGridItemsDetails(List<TextField> allTextFieldsFromGridItemsDetails) {
		this.allTextFieldsFromGridItemsDetails = allTextFieldsFromGridItemsDetails;
	}

	public Binder<OverrideConfigEntity> getBinder() {
		return binder;
	}

	public void setBinder(Binder<OverrideConfigEntity> binder) {
		this.binder = binder;
	}

}
