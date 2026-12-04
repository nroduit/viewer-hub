/*
 *  Copyright (c) 2022-2026 Weasis Team and other contributors.
 *
 *  This program and the accompanying materials are made available under the terms of the Eclipse
 *  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 *  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.viewer.hub.back.controller;

import freemarker.template.Configuration;
import freemarker.template.Template;
import org.junit.jupiter.api.Test;
import org.viewer.hub.back.util.PackageUtil;

import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Renders the launch configuration the Weasis clients read.
 */
class LaunchConfigTemplateTest {

	private static String render(Map<String, Object> model) throws Exception {
		Configuration configuration = new Configuration(Configuration.VERSION_2_3_32);
		configuration.setClassLoaderForTemplateLoading(LaunchConfigTemplateTest.class.getClassLoader(), "templates");
		Template template = configuration.getTemplate("launchConfigTemplate.ftlh");
		StringWriter out = new StringWriter();
		template.process(model, out);
		return out.toString();
	}

	private static Map<String, Object> model() {
		Map<String, Object> model = new HashMap<>();
		model.put("viewerHubServerUrl", "http://hub.lan");
		model.put("svr", "http://hub.lan");
		model.put("cdb", "http://hub.lan/weasis/package/5.1.0/build-1");
		model.put("cfg", "http://hub.lan/overrideConfig/properties?packageVersionId=5");
		model.put("cfg5", "http://hub.lan/overrideConfig/5/2/1/base.json");
		model.put("user", "user");
		model.put("i18nVersion", "5.0.0");
		return model;
	}

	@Test
	void should_giveTheCodebase_when_aPackageIsServed() throws Exception {
		Map<String, Object> model = model();
		model.put("pro", new String[] { "weasis.pref.url http://hub.lan/weasisconfig/ws/preferences" });

		String xml = render(model);

		assertTrue(xml.contains("name=\"weasis.codebase.url\" value= \"http://hub.lan/weasis/package/5.1.0/build-1\""),
				xml);
		assertTrue(xml.contains("name=\"weasis.i18n\""), xml);
		assertFalse(xml.contains("weasis.package.refused"), xml);
		// A 4.x client reads the configuration of the package from the Felix key
		assertTrue(xml.contains(
				"name=\"felix.config.properties\" value=\"http://hub.lan/overrideConfig/properties?packageVersionId=5\""),
				xml);
		assertFalse(xml.contains("weasis.config.properties"), xml);
	}

	@Test
	void should_nameTheConfigurationKeyOfWeasis5_when_thePackageIsChosenByFacts() throws Exception {
		Map<String, Object> model = model();
		model.put(PackageUtil.FREEMARKER_CONFIG_PROPERTY_NAME, PackageUtil.WEASIS_5_CONFIG_PROPERTY);
		model.put("pro", new String[] {});

		String xml = render(model);

		// A path ending with base.json, so that the signature asked beside it is base.json.sig
		assertTrue(xml.contains("name=\"weasis.config.properties\" value=\"http://hub.lan/overrideConfig/5/2/1/base.json\""),
				xml);
		assertFalse(xml.contains("felix.config.properties"), xml);
	}

	@Test
	void should_giveTheReasonAndNoCodebase_when_thePackageIsRefused() throws Exception {
		Map<String, Object> model = model();
		model.put(PackageUtil.FREEMARKER_PACKAGE_REFUSED, "true");
		model.put("pro", new String[] { "weasis.pref.url http://hub.lan/weasisconfig/ws/preferences",
				"weasis.package.refused 5.2.0 needs JDK 27, client runs 25; needs bootstrap protocol [2], client speaks 1" });

		String xml = render(model);

		assertFalse(xml.contains("weasis.codebase.url"), xml);
		assertFalse(xml.contains("felix.config.properties"), xml);
		assertFalse(xml.contains("name=\"weasis.i18n\""), xml);
		assertTrue(xml.contains("<property name=\"weasis.package.refused\" "
				+ "value=\"5.2.0 needs JDK 27, client runs 25; needs bootstrap protocol [2], client speaks 1\"/>"),
				xml);
		assertTrue(xml.contains("name=\"weasis.user\" value=\"user\""), xml);
	}

	/**
	 * A Weasis 5 package that carries its translations is read from its own codebase: a
	 * release client loads only the translation packages its signed integrity list names.
	 */
	@Test
	void should_readTheTranslationsOfThePackage_when_itCarriesThem() throws Exception {
		Map<String, Object> model = model();
		model.put(PackageUtil.FREEMARKER_I18N_BUNDLED, "true");
		model.put("pro", new String[] {});

		String xml = render(model);

		assertTrue(xml.contains(
				"<property name=\"weasis.i18n\" value=\"http://hub.lan/weasis/package/5.1.0/build-1/bundle-i18n\" />"),
				xml);
		assertFalse(xml.contains("/weasis/i18n/"), xml);

		// Otherwise the distribution uploaded apart
		model.remove(PackageUtil.FREEMARKER_I18N_BUNDLED);
		assertTrue(render(model).contains("value=\"http://hub.lan/weasis/i18n/5.0.0\""), render(model));
	}

}
