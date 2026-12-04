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

import org.viewer.hub.back.util.VersionFacts.Agent;
import org.viewer.hub.back.util.VersionFacts.Version;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Chooses the package a Weasis 5 client runs: the requirements a package declares in its
 * base.json (weasis.requires.jdk, .modules, .bootstrap) are checked against the facts
 * the client reports. The answer depends on the facts and the packages only.
 */
public final class PackageEvaluator {

	public static final String REQUIRES_JDK = "weasis.requires.jdk";

	public static final String REQUIRES_MODULES = "weasis.requires.modules";

	public static final String REQUIRES_BOOTSTRAP = "weasis.requires.bootstrap";

	/** First major version whose packages are chosen by facts. */
	public static final int FIRST_FACTS_MAJOR = 5;

	/** Reason of a package whose launcher set failed to start on the client */
	public static final String FAILED_TO_START = "its launcher set failed to start on this client";

	private static final Pattern JDK = Pattern.compile("^(?:1\\.)?(\\d{1,4})(?:\\D.*)?$");

	private static final Pattern PROTOCOL_RANGE = Pattern.compile("^(\\d{1,4})(?:-(\\d{1,4}))?$");

	private static final int MAX_PROTOCOLS = 64;

	private PackageEvaluator() {
	}

	/**
	 * What a package requires of the runtime of a client.
	 */
	public record Requirements(int jdk, List<String> modules, Set<Integer> bootstrap) {

		/**
		 * The requirements declared by the three values; empty when one is missing or
		 * does not parse, in which case the package cannot be served by facts.
		 */
		public static Optional<Requirements> parse(String jdk, String modules, String bootstrap) {
			if (jdk == null || modules == null || bootstrap == null) {
				return Optional.empty();
			}
			Matcher j = JDK.matcher(jdk.strip());
			Optional<List<String>> names = VersionFacts.parseModules(modules.strip().replaceAll("\\s+", ","));
			Set<Integer> protocols = protocols(bootstrap);
			if (!j.matches() || names.isEmpty() || protocols.isEmpty()) {
				return Optional.empty();
			}
			return Optional.of(new Requirements(Integer.parseInt(j.group(1)), names.get(), protocols));
		}

		private static Set<Integer> protocols(String value) {
			Set<Integer> protocols = new TreeSet<>();
			for (String part : value.split("[,\\s]+")) {
				if (part.isBlank()) {
					continue;
				}
				Matcher r = PROTOCOL_RANGE.matcher(part);
				if (!r.matches()) {
					return Set.of();
				}
				int from = Integer.parseInt(r.group(1));
				int to = r.group(2) == null ? from : Integer.parseInt(r.group(2));
				if (to < from || to - from >= MAX_PROTOCOLS) {
					return Set.of();
				}
				for (int i = from; i <= to; i++) {
					protocols.add(i);
				}
			}
			return protocols;
		}

		/**
		 * The requirements the facts do not satisfy, in the words of a refusal; a
		 * requirement against a fact the client did not send is not satisfied.
		 */
		public List<String> unsatisfied(Agent agent, List<String> clientModules) {
			List<String> reasons = new ArrayList<>();
			if (agent.jdk() == null) {
				reasons.add("needs JDK " + this.jdk + ", the client does not report its JDK (jv)");
			}
			else if (this.jdk > agent.jdk()) {
				reasons.add("needs JDK " + this.jdk + ", client runs " + agent.jdk());
			}
			if (clientModules == null) {
				reasons.add("needs runtime modules, the client does not report its modules");
			}
			else {
				Set<String> present = new HashSet<>(clientModules);
				List<String> missing = this.modules.stream().filter(m -> !present.contains(m)).toList();
				if (!missing.isEmpty()) {
					reasons.add("missing module " + String.join(", ", missing));
				}
			}
			if (agent.bootstrapMin() == null) {
				reasons.add("needs bootstrap protocol " + this.bootstrap
						+ ", the client does not report its protocol (bp)");
			}
			else if (this.bootstrap.stream().noneMatch(p -> p >= agent.bootstrapMin() && p <= agent.bootstrapMax())) {
				reasons.add("needs bootstrap protocol " + this.bootstrap + ", client speaks " + agent.bootstrapMin()
						+ (agent.bootstrapMax().equals(agent.bootstrapMin()) ? "" : "-" + agent.bootstrapMax()));
			}
			return reasons;
		}
	}

	/**
	 * A package of the channel.
	 *
	 * @param version the full version of the package (numeric part and qualifier)
	 * @param requirements what it declares, null when it declares nothing usable
	 * @param ref the object the caller wants back
	 */
	public record Candidate<T>(String version, Requirements requirements, T ref) {
	}

	/** Why a candidate was not served. */
	public record Rejection(String version, List<String> reasons) {

		@Override
		public String toString() {
			return this.version + " " + String.join(", ", this.reasons);
		}
	}

	/**
	 * The outcome of a selection.
	 *
	 * @param served the package to serve, null when none can be
	 * @param rejected the newer packages that were examined and rejected, newest first
	 */
	public record Selection<T>(Candidate<T> served, List<Rejection> rejected) {

		/** The reason of a refusal, bounded to fit a launch property. */
		public String refusal() {
			if (this.rejected.isEmpty()) {
				return "no package of this major version is installed on the server";
			}
			String text = String.join("; ", this.rejected.stream().map(Rejection::toString).toList());
			return text.length() > 500 ? text.substring(0, 497) + "..." : text;
		}
	}

	/**
	 * Among the candidates with the major version of the client, newest numeric version
	 * first, the first one whose requirements all hold.
	 */
	public static <T> Selection<T> select(List<Candidate<T>> candidates, Agent agent, List<String> clientModules) {
		return select(candidates, agent, clientModules, c -> false);
	}

	/**
	 * The same selection, skipping the candidates whose launcher set failed to start on
	 * the client: the next one whose requirements hold is served instead.
	 */
	public static <T> Selection<T> select(List<Candidate<T>> candidates, Agent agent, List<String> clientModules,
			Predicate<Candidate<T>> failedToStart) {
		List<Rejection> rejected = new ArrayList<>();
		if (agent == null || agent.client() == null) {
			return new Selection<>(null, rejected);
		}
		record Parsed<C>(Candidate<C> candidate, Version version) {
		}
		List<Parsed<T>> sameMajor = candidates.stream()
			.map(c -> new Parsed<>(c, VersionFacts.parse(c.version()).orElse(null)))
			.filter(p -> p.version() != null && p.version().major() == agent.client().major())
			// Newest first; the full text settles two packages of the same numeric part
			.sorted(Comparator.<Parsed<T>, Version>comparing(Parsed::version, Version::compareNumeric)
				.thenComparing(p -> p.candidate().version())
				.reversed())
			.toList();
		for (Parsed<T> p : sameMajor) {
			Requirements requirements = p.candidate().requirements();
			List<String> reasons = requirements == null ? List.of("declares no usable weasis.requires.* values")
					: requirements.unsatisfied(agent, clientModules);
			if (reasons.isEmpty() && failedToStart.test(p.candidate())) {
				reasons = List.of(FAILED_TO_START);
			}
			if (reasons.isEmpty()) {
				return new Selection<>(p.candidate(), rejected);
			}
			rejected.add(new Rejection(p.candidate().version(), reasons));
		}
		return new Selection<>(null, rejected);
	}

}
