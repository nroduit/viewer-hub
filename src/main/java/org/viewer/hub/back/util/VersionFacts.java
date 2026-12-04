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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
* The grammar shared with the Weasis launcher to decide which package an installation
* runs: how a version splits into a numeric part and a qualifier, how two versions
* compare, and how the facts of a client are read from its agent string and its module
* header. A port of org.weasis.launcher.VersionFacts of Weasis; the cases of
* version-facts-cases.json (copied from the Weasis repository into the test resources)
* are the contract both sides pass. Nothing here throws on a malformed input.
*/
public final class VersionFacts {

	public static final int MAX_VERSION_LENGTH = 64;
	public static final int MAX_AGENT_LENGTH = 1024;
	public static final int MAX_MODULES_LENGTH = 4096;

	public static final int MAX_FAILED_SETS_LENGTH = 1024;

	private static final Pattern VERSION = Pattern.compile("^(\\d+(?:\\.\\d+)*+)([^\\d.].*)?$");
	private static final Pattern AGENT =
			Pattern.compile("(?i)weasis/(\\S*)\\s*(?:\\(([^)]*)\\))?");
	private static final Pattern TOKEN = Pattern.compile("^([a-z]+):(.*)$");
	private static final Pattern MODULE = Pattern.compile("^[A-Za-z0-9._]+$");
	private static final Pattern LAUNCHER_SET = Pattern.compile("^[0-9a-f]{8,64}$");

	private static final Pattern RANGE = Pattern.compile("^(\\d{1,9})(?:-(\\d{1,9}))?$");

	private VersionFacts() {}

	/**
	* A version split once: two to four integer components, then a qualifier ({@code -SNAPSHOT},
	* {@code -beta.1}) which names a channel and never takes part in a comparison.
	*/
	public record Version(int[] numeric, String qualifier) {

		public int major() {
			return numeric[0];
		}

		/** Compares the numeric parts, a missing component read as zero. */
		public int compareNumeric(Version other) {
			for (int i = 0; i < 4; i++) {
				int c = Integer.compare(component(i), other.component(i));
				if (c != 0) {
					return c;
				}
			}
			return 0;
		}

		private int component(int index) {
			return index < numeric.length ? numeric[index] : 0;
		}

		public String numericText() {
			StringBuilder sb = new StringBuilder();
			for (int n : numeric) {
				sb.append(sb.isEmpty() ? "" : ".").append(n);
			}
			return sb.toString();
		}

		@Override
		public String toString() {
			return numericText() + qualifier;
		}
	}

	/** The version of {@code text}, empty when it does not follow the grammar. */
	public static Optional<Version> parse(String text) {
		if (text == null) {
			return Optional.empty();
		}
		String value = text.strip();
		if (value.isEmpty() || value.length() > MAX_VERSION_LENGTH) {
			return Optional.empty();
		}
		Matcher m = VERSION.matcher(value);
		if (!m.matches()) {
			return Optional.empty();
		}
		String[] parts = m.group(1).split("\\.");
		if (parts.length < 2 || parts.length > 4) {
			return Optional.empty();
		}
		int[] numeric = new int[parts.length];
		for (int i = 0; i < parts.length; i++) {
			if (parts[i].length() > 10) {
				return Optional.empty();
			}
			long n = Long.parseLong(parts[i]);
			if (n > Integer.MAX_VALUE) {
				return Optional.empty();
			}
			numeric[i] = (int) n;
		}
		return Optional.of(new Version(numeric, m.group(2) == null ? "" : m.group(2)));
	}

	/**
	* Whether the numeric part of {@code local} is below the one of {@code minimum}; empty when
	* either does not parse, which a caller logs and does not act on.
	*/
	public static Optional<Boolean> isBelow(String local, String minimum) {
		Optional<Version> loc = parse(local);
		Optional<Version> min = parse(minimum);
		if (loc.isEmpty() || min.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(loc.get().compareNumeric(min.get()) < 0);
	}

	/**
	* What a client says about itself in its agent string.
	*
	* @param client the version of the installation ({@code Weasis/R}), null when absent or
	*     unreadable
	* @param profile the {@code pf:} token, null when absent
	* @param revision the {@code rv:} token, the full version of the package in use, null when absent
	* @param jdk the {@code jv:} token, the JDK major of the installed runtime, null when absent
	* @param bootstrapMin the lowest bootstrap protocol of the {@code bp:} token, null when absent
	* @param bootstrapMax the highest one, the same as the lowest for a single value
	* @param error why the string cannot be used, null when it can
	*/
	public record Agent(
			Version client,
			String profile,
			String revision,
			Integer jdk,
			Integer bootstrapMin,
			Integer bootstrapMax,
			String error) {

		/** A string that does not come from this application. */
		public boolean foreign() {
			return client == null && error == null;
		}

		/** An installation without a bootstrap (Weasis 4): it reports neither a JDK nor a protocol. */
		public boolean preSplit() {
			return client != null && error == null && jdk == null && bootstrapMin == null;
		}

		static Agent unusable(String error) {
			return new Agent(null, null, null, null, null, null, error);
		}
	}

	/**
	* Reads {@code Weasis/R (…; key:value; …)}: the tokens are separated by {@code ;}, a token
	* without a lowercase key before its colon is not a fact (the name of the system), an unknown key
	* is ignored, and a key given twice or a value that does not parse makes the string unusable.
	*/
	public static Agent parseAgent(String agent) {
		if (agent == null || agent.length() > MAX_AGENT_LENGTH) {
			return Agent.unusable(agent == null ? null : "agent string too long");
		}
		Matcher m = AGENT.matcher(agent);
		if (!m.find()) {
			return Agent.unusable(null);
		}
		Optional<Version> client = parse(m.group(1));
		if (client.isEmpty()) {
			return Agent.unusable("unreadable version " + m.group(1));
		}
		Map<String, String> tokens = new HashMap<>();
		if (m.group(2) != null) {
			for (String part : m.group(2).split(";")) {
				Matcher t = TOKEN.matcher(part.strip());
				if (t.matches() && tokens.put(t.group(1), t.group(2).strip()) != null) {
					return Agent.unusable("repeated token " + t.group(1));
				}
			}
		}
		Integer jdk = null;
		Integer bpMin = null;
		Integer bpMax = null;
		String jv = tokens.get("jv");
		if (jv != null) {
			Matcher r = RANGE.matcher(jv);
			if (!r.matches() || r.group(2) != null) {
				return Agent.unusable("unreadable token jv:" + jv);
			}
			jdk = Integer.valueOf(r.group(1));
		}
		String bp = tokens.get("bp");
		if (bp != null) {
			Matcher r = RANGE.matcher(bp);
			if (!r.matches()) {
				return Agent.unusable("unreadable token bp:" + bp);
			}
			bpMin = Integer.valueOf(r.group(1));
			bpMax = r.group(2) == null ? bpMin : Integer.valueOf(r.group(2));
			if (bpMax < bpMin) {
				return Agent.unusable("unreadable token bp:" + bp);
			}
		}
		return new Agent(
				client.get(), tokens.get("pf"), tokens.get("rv"), jdk, bpMin, bpMax, null);
	}

	/**
	* The module names of a {@code Weasis-Runtime-Modules} header, sorted and without duplicates;
	* empty when the header is absent, too long or holds a name outside {@code [A-Za-z0-9._]}.
	*/
	public static Optional<List<String>> parseModules(String header) {
		if (header == null || header.isBlank() || header.length() > MAX_MODULES_LENGTH) {
			return Optional.empty();
		}
		TreeSet<String> names = new TreeSet<>();
		for (String part : header.split(",")) {
			String name = part.strip();
			if (name.isEmpty()) {
				continue;
			}
			if (!MODULE.matcher(name).matches()) {
				return Optional.empty();
			}
			names.add(name);
		}
		return names.isEmpty() ? Optional.empty() : Optional.of(new ArrayList<>(names));
	}

	/**
	* The launcher sets that failed to start on the client, from the Weasis-Bootstrap-Failed
	* header: comma separated beginnings of their digests, lower case; empty when the header is
	* absent, too long or holds a value that is not 8 to 64 hexadecimal digits.
	*/
	public static List<String> parseFailedLauncherSets(String header) {
		if (header == null || header.isBlank() || header.length() > MAX_FAILED_SETS_LENGTH) {
			return List.of();
		}
		List<String> sets = new ArrayList<>();
		for (String part : header.split(",")) {
			String set = part.strip().toLowerCase(Locale.ROOT);
			if (!LAUNCHER_SET.matcher(set).matches()) {
				return List.of();
			}
			sets.add(set);
		}
		return List.copyOf(sets);
	}

	/**
	* The key under which an answer for these facts is remembered: the same facts in another order
	* give the same key.
	*/
	public static String canonical(Agent agent, List<String> modules) {
		if (agent == null || agent.client() == null) {
			return "";
		}
		return String.join(
				";",
				Arrays.asList(
						"r:" + agent.client().numericText(),
						"jv:" + (agent.jdk() == null ? "" : agent.jdk()),
						"bp:"
								+ (agent.bootstrapMin() == null
										? ""
										: agent.bootstrapMin() + "-" + agent.bootstrapMax()),
						"m:" + (modules == null ? "" : String.join(",", new TreeSet<>(modules)))));
	}
}
