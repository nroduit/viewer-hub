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

package org.viewer.hub.back.util;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.viewer.hub.back.util.PackageEvaluator.Candidate;
import org.viewer.hub.back.util.PackageEvaluator.Requirements;
import org.viewer.hub.back.util.PackageEvaluator.Selection;
import org.viewer.hub.back.util.VersionFacts.Agent;
import org.viewer.hub.back.util.VersionFacts.Version;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the golden cases shared with the Weasis launcher: the copy of
 * version-facts-cases.json must stay identical to the one of the Weasis repository.
 */
class VersionFactsTest {

	private static Map<String, Object> cases;

	@BeforeAll
	@SuppressWarnings("unchecked")
	static void read() throws Exception {
		try (InputStream in = VersionFactsTest.class.getResourceAsStream("/weasis/version-facts-cases.json")) {
			cases = new ObjectMapper().readValue(in, Map.class);
		}
	}

	@SuppressWarnings("unchecked")
	private static List<Map<String, Object>> list(Object value) {
		return (List<Map<String, Object>>) value;
	}

	private static int[] ints(Object value) {
		return ((List<?>) value).stream().mapToInt(n -> ((Number) n).intValue()).toArray();
	}

	@Test
	void should_keepTheLimitsOfTheFixture() {
		Map<?, ?> limits = (Map<?, ?>) cases.get("limits");
		assertEquals(limits.get("version"), VersionFacts.MAX_VERSION_LENGTH);
		assertEquals(limits.get("agent"), VersionFacts.MAX_AGENT_LENGTH);
		assertEquals(limits.get("modules"), VersionFacts.MAX_MODULES_LENGTH);
		assertNotNull(VersionFacts.parseAgent("Weasis/5.0.0 (" + "x".repeat(1024) + ")").error());
		assertTrue(VersionFacts.parseModules("a,".repeat(2049)).isEmpty());
		assertTrue(VersionFacts.parse(null).isEmpty());
		assertTrue(VersionFacts.parseAgent(null).foreign());
	}

	@Test
	void should_splitVersions_when_parsingTheFixtureVersions() {
		for (Map<String, Object> c : list(cases.get("versions"))) {
			String in = (String) c.get("in");
			Optional<Version> version = VersionFacts.parse(in);
			if (c.get("numeric") == null) {
				assertTrue(version.isEmpty(), in);
			}
			else {
				assertTrue(version.isPresent(), in);
				assertArrayEquals(ints(c.get("numeric")), version.get().numeric(), in);
				assertEquals(c.get("qualifier"), version.get().qualifier(), in);
			}
		}
	}

	@Test
	void should_compareNumericParts_when_orderingTheFixtureVersions() {
		for (Map<String, Object> c : list(cases.get("order"))) {
			Version a = VersionFacts.parse((String) c.get("a")).orElseThrow();
			Version b = VersionFacts.parse((String) c.get("b")).orElseThrow();
			int expected = ((Number) c.get("compare")).intValue();
			assertEquals(expected, Integer.signum(a.compareNumeric(b)), a + " / " + b);
			assertEquals(-expected, Integer.signum(b.compareNumeric(a)), b + " / " + a);
		}
	}

	@Test
	void should_readClientFacts_when_parsingTheFixtureAgents() {
		for (Map<String, Object> c : list(cases.get("agents"))) {
			String in = (String) c.get("in");
			Agent agent = VersionFacts.parseAgent(in);
			switch ((String) c.get("status")) {
				case "foreign" -> assertTrue(agent.foreign(), in);
				case "error" -> {
					assertNotNull(agent.error(), in);
					assertNull(agent.client(), in);
				}
				default -> {
					assertNull(agent.error(), in);
					assertEquals(c.get("client"), agent.client().toString(), in);
					assertEquals(c.get("profile"), agent.profile(), in);
					assertEquals(c.get("revision"), agent.revision(), in);
					assertEquals(c.get("preSplit"), agent.preSplit(), in);
					assertEquals(c.get("jdk"), agent.jdk(), in);
					if (c.get("bootstrap") == null) {
						assertNull(agent.bootstrapMin(), in);
					}
					else {
						assertArrayEquals(ints(c.get("bootstrap")),
								new int[] { agent.bootstrapMin(), agent.bootstrapMax() }, in);
					}
				}
			}
		}
	}

	@Test
	void should_sortAndDeduplicate_when_parsingTheFixtureModuleHeaders() {
		for (Map<String, Object> c : list(cases.get("modules"))) {
			String in = (String) c.get("in");
			assertEquals(Optional.ofNullable(c.get("out")), VersionFacts.parseModules(in).map(l -> (Object) l), in);
		}
	}

	@Test
	void should_giveTheSameKey_when_theFactsAreTheSame() {
		for (Map<String, Object> c : list(cases.get("canonical"))) {
			String a = key((Map<?, ?>) c.get("a"));
			String b = key((Map<?, ?>) c.get("b"));
			assertEquals(c.get("same"), a.equals(b), a + " / " + b);
		}
	}

	private static String key(Map<?, ?> side) {
		return VersionFacts.canonical(VersionFacts.parseAgent((String) side.get("agent")),
				VersionFacts.parseModules((String) side.get("modules")).orElse(null));
	}

	@Test
	void should_serveTheNewestPackageWhoseRequirementsHold_when_selectingForTheFixtureClients() {
		Map<?, ?> selection = (Map<?, ?>) cases.get("selection");
		List<Candidate<String>> packages = list(selection.get("packages")).stream()
			.map(p -> new Candidate<>((String) p.get("version"),
					Requirements
						.parse((String) p.get("jdk"), (String) p.get("modules"), (String) p.get("bootstrap"))
						.orElseThrow(),
					(String) p.get("version")))
			.toList();
		for (Map<String, Object> client : list(selection.get("clients"))) {
			Agent agent = VersionFacts.parseAgent((String) client.get("agent"));
			List<String> modules = VersionFacts.parseModules((String) client.get("modules")).orElse(null);
			Selection<String> result = PackageEvaluator.select(packages, agent, modules);
			String about = (String) client.get("about");
			assertEquals(client.get("served"), result.served() == null ? null : result.served().ref(), about);
			if (result.served() == null) {
				assertFalse(result.refusal().isBlank(), about);
			}
		}
	}

	@Test
	void should_refuseWithTheFailedRequirements_when_noPackageFits() {
		Candidate<String> pack = new Candidate<>("5.2.0",
				Requirements.parse("27", "java.base,jdk.incubator.vector", "2").orElseThrow(), "5.2.0");
		Selection<String> result = PackageEvaluator.select(List.of(pack, new Candidate<>("5.1.0", null, "5.1.0")),
				VersionFacts.parseAgent("Weasis/5.0.1 (jv:25; bp:1)"), List.of("java.base"));
		assertNull(result.served());
		assertEquals(
				"5.2.0 needs JDK 27, client runs 25, missing module jdk.incubator.vector, "
						+ "needs bootstrap protocol [2], client speaks 1; 5.1.0 declares no usable weasis.requires.* values",
				result.refusal());
	}

	@Test
	void should_notParseRequirements_when_oneIsMissingOrUnreadable() {
		assertTrue(Requirements.parse("25", "java.base", null).isEmpty());
		assertTrue(Requirements.parse("x", "java.base", "1").isEmpty());
		assertTrue(Requirements.parse("25", "java base!", "1").isEmpty());
		assertTrue(Requirements.parse("25", "java.base", "2-1").isEmpty());
		assertTrue(Requirements.parse("25", "java.base", "1-100000").isEmpty());
		assertEquals(List.of(1, 2, 3),
				List.copyOf(Requirements.parse("25", "java.base java.desktop", "1-2,3").orElseThrow().bootstrap()));
	}


	@Test
	void should_readEveryFailedLauncherSet_when_parsingTheBootstrapFailedHeader() {
		assertEquals(List.of("abcdef123456", "0123456789ab"),
				VersionFacts.parseFailedLauncherSets("ABCDEF123456, 0123456789ab"));
		// A single value, as the first Weasis 5 builds send it
		assertEquals(List.of("abcdef123456"), VersionFacts.parseFailedLauncherSets("abcdef123456"));
		assertEquals(List.of(), VersionFacts.parseFailedLauncherSets(null));
		assertEquals(List.of(), VersionFacts.parseFailedLauncherSets("abcdef123456,not-hex"));
		assertEquals(List.of(), VersionFacts.parseFailedLauncherSets("abc"));
		assertEquals(List.of(), VersionFacts.parseFailedLauncherSets("abcdef123456,".repeat(100) + "abcdef123456"));
	}
}
