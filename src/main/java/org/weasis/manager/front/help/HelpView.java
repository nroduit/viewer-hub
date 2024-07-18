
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

package org.weasis.manager.front.help;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.weasis.manager.front.layouts.MainLayout;

@Route(value = HelpView.ROUTE, layout = MainLayout.class)
@PageTitle("Weasis Manager - Help")
@Tag("help-view")
@Uses(Icon.class)
public class HelpView extends VerticalLayout {

	public static final String VIEW_NAME = "Help";

	public static final String ROUTE = "help";

	public HelpView() {
		this.setSizeFull();
		H1 heading = new H1("Help");

		H2 genDocHead = new H2("General Documentation");

		// General documentation
		Anchor generalDoc = new Anchor("http://wiki.hcuge.ch/display/APPPAT/Weasis+Manager", "General documentation");
		generalDoc.setTarget("_blank");

		// Features
		H2 featuresHead = new H2("Features");
		// Weasis viewer launch
		Anchor weasisViewerLaunchFeature = new Anchor(
				"http://wiki.hcuge.ch/display/APPPAT/Lancement+de+la+visionneuse+Weasis", "Weasis viewer launch");
		weasisViewerLaunchFeature.setTarget("_blank");
		// Association
		Anchor associationFeature = new Anchor("http://wiki.hcuge.ch/pages/viewpage.action?pageId=165627779",
				"Association of user or host to groups");
		associationFeature.setTarget("_blank");
		// Manifest construction
		Anchor manifestFeature = new Anchor("http://wiki.hcuge.ch/pages/viewpage.action?pageId=165627969",
				"Manifest construction");
		manifestFeature.setTarget("_blank");
		// Manifest storage in redis cache
		Anchor manifestCacheFeature = new Anchor(
				"http://wiki.hcuge.ch/display/APPPAT/Cache+redis%3A+stockage+des+manifestes",
				"Manifest storage in redis cache");
		manifestCacheFeature.setTarget("_blank");
		// Package Minio/S3
		Anchor packageS3Feature = new Anchor("http://wiki.hcuge.ch/display/APPPAT/Gestion+des+versions+de+Weasis",
				"Weasis package management: bundle storage on Minio/S3");
		packageS3Feature.setTarget("_blank");
		// Specific groups launch
		Anchor packageSpecificGroupLaunchFeature = new Anchor(
				"http://wiki.hcuge.ch/pages/viewpage.action?pageId=165628146",
				"Weasis package management: specific group launch");
		packageSpecificGroupLaunchFeature.setTarget("_blank");
		// Live changed of Weasis properties
		Anchor packageLiveChangeWeasisPropertiesFeature = new Anchor(
				"http://wiki.hcuge.ch/pages/viewpage.action?pageId=165628157",
				"Weasis package management: live changed of Weasis properties");
		packageLiveChangeWeasisPropertiesFeature.setTarget("_blank");
		// Versions management of i18n translations used by Weasis
		Anchor i18nTranslationsFeature = new Anchor("http://wiki.hcuge.ch/display/APPPAT/Traductions+I18n",
				" Versions management of i18n translations used by Weasis");
		i18nTranslationsFeature.setTarget("_blank");
		// Compatibility management between versions of Weasis installed on clients
		// and versions of resources uploaded in Weasis-Manager (storage on Minio S3 +
		// cache)
		Anchor compatibilityFeature = new Anchor("http://wiki.hcuge.ch/pages/viewpage.action?pageId=165628196",
				"Compatibility management of Weasis versions");
		compatibilityFeature.setTarget("_blank");
		// Pacs connectors
		Anchor pacsConnectorFeature = new Anchor("http://wiki.hcuge.ch/display/APPPAT/Connecteurs",
				"Pacs connector management");
		pacsConnectorFeature.setTarget("_blank");
		// OAuth2 tokens for dcm4chee pacs
		Anchor oAuth2TokenDcm4cheeFeature = new Anchor(
				"http://wiki.hcuge.ch/display/APPPAT/Authentification+OAuth2+pacs+dcm4chee",
				"OAuth2 tokens for dcm4chee pacs");
		oAuth2TokenDcm4cheeFeature.setTarget("_blank");
		// Cryptography of launch urls
		Anchor launchUrlCryptographyFeature = new Anchor("http://wiki.hcuge.ch/display/APPPAT/Cryptographie",
				"Cryptography of launch urls");
		launchUrlCryptographyFeature.setTarget("_blank");

		// Add links
		VerticalLayout layout = new VerticalLayout();
		layout.add(heading, genDocHead, generalDoc, featuresHead, weasisViewerLaunchFeature, associationFeature,
				manifestFeature, manifestCacheFeature, packageS3Feature, packageSpecificGroupLaunchFeature,
				packageLiveChangeWeasisPropertiesFeature, i18nTranslationsFeature, compatibilityFeature,
				pacsConnectorFeature, oAuth2TokenDcm4cheeFeature, launchUrlCryptographyFeature);
		this.add(layout);
	}

}
