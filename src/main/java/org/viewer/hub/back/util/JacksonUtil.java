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

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.viewer.hub.back.controller.exception.TechnicalException;
import org.viewer.hub.back.entity.OverrideConfigEntity;
import org.viewer.hub.back.entity.WeasisPropertyEntity;
import org.viewer.hub.back.model.version.MinimalReleaseVersion;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.databind.ser.std.StdSerializer;
import tools.jackson.dataformat.javaprop.JavaPropsMapper;
import tools.jackson.dataformat.javaprop.JavaPropsSchema;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@NoArgsConstructor
public class JacksonUtil {

	/** Key of the integrity object in a Weasis base.json */
	private static final String INTEGRITY = "integrity";

	/**
	 * Transform object in Json String
	 * @param objectToSerialize object to serialize
	 * @return String built
	 */
	public static String serializeIntoJson(Object objectToSerialize) {
		String objectSerialized = null;
		try {
			objectSerialized = JsonMapper.builder().build().writeValueAsString(objectToSerialize);
		}
		catch (JacksonException e) {
			LOG.error("Issue when serializing:%s".formatted(e.getMessage()));
		}
		return objectSerialized;
	}

	/**
	 * Transform object in Properties String
	 * @param objectToSerialize object to serialize
	 * @return String built
	 */
	public static String serializeIntoProperties(Object objectToSerialize) {
		String objectSerialized = null;
		try {
			objectSerialized = JavaPropsMapper.builder().build().writeValueAsString(objectToSerialize);
		}
		catch (JacksonException e) {
			LOG.error("Issue when serializing:%s".formatted(e.getMessage()));
		}
		return objectSerialized;
	}

	/**
	 * Transform object using a custom serializer in Properties String
	 * @param objectToSerialize object to serialize
	 * @return String built
	 */
	public static <T> String customPropertiesSerializer(Object objectToSerialize, StdSerializer<T> stdSerializer,
			Class<T> classToSerialize) {
		String objectSerialized = null;
		try {
			SimpleModule module = new SimpleModule();
			module.addSerializer(classToSerialize, stdSerializer);
			JavaPropsMapper javaPropsMapper = JavaPropsMapper.builder().addModule(module).build();
			objectSerialized = javaPropsMapper.writeValueAsString(objectToSerialize);
		}
		catch (JacksonException e) {
			LOG.error("Issue when serializing:%s".formatted(e.getMessage()));
		}
		return objectSerialized;
	}

	/**
	 * The integrity object of a Weasis base.json as compact JSON, empty when it has none.
	 * @param inputStream base.json to read
	 * @return the integrity object, or an empty string
	 */
	public static String extractIntegrity(InputStream inputStream) {
		JsonNode integrity = JsonMapper.builder().build().readTree(inputStream).get(INTEGRITY);
		return integrity != null && integrity.isObject() ? integrity.toString() : "";
	}

	/**
	 * The integrity object with the expiry of the signature of the hub, which the Weasis
	 * client checks under the signature.
	 * @param integrity integrity object as compact JSON, empty or null when none
	 * @param expires expiry of the signature
	 * @return the integrity object with "expires"
	 */
	public static String integrityWithExpiry(String integrity, java.time.Instant expires) {
		ObjectMapper mapper = JsonMapper.builder().build();
		ObjectNode node = integrity == null || integrity.isBlank() ? mapper.createObjectNode()
				: (ObjectNode) mapper.readTree(integrity);
		node.put("expires", expires.toString());
		return node.toString();
	}

	/**
	 * Serialize a configuration as a Weasis base.json, with the integrity object of its
	 * package when there is one.
	 * @param overrideConfigEntity configuration to serialize
	 * @param integrity integrity object of the package, null or empty when it has none
	 * @return the base.json content
	 */
	public static String serializeBaseJson(OverrideConfigEntity overrideConfigEntity, String integrity) {
		ObjectMapper mapper = JsonMapper.builder().build();
		ObjectNode root = mapper.createObjectNode();
		if (integrity != null && !integrity.isBlank()) {
			root.set(INTEGRITY, mapper.readTree(integrity));
		}
		root.setAll((ObjectNode) mapper.valueToTree(overrideConfigEntity));
		return mapper.writeValueAsString(root);
	}

	/**
	 * Build an OverrideConfigEntity based on a json InputStream
	 * @param inputStream InputStream to evaluate
	 * @return OverrideConfigEntity built
	 */
	public static OverrideConfigEntity deserializeJsonOverrideConfigEntity(InputStream inputStream) {
		OverrideConfigEntity overrideConfigEntity;
		ObjectMapper objectMapper = JsonMapper.builder().build();
		try {
			overrideConfigEntity = objectMapper.readValue(inputStream, new TypeReference<>() {
			});

			// The default value corresponds to the value of the property
			overrideConfigEntity.getWeasisPropertyEntities().forEach(p -> p.setDefaultValue(p.getValue()));
		}
		catch (JacksonException e) {
			throw new TechnicalException(
					"Issue when deserializing Json OverrideConfigEntity InputStream:" + e.getMessage());
		}
		return overrideConfigEntity;
	}

	/**
	 * Build an OverrideConfigEntity and fill with the WeasisProperties of this entity
	 * based on inputStream of a property config file
	 * @param inputStream InputStream to evaluate
	 * @return OverrideConfigEntity built filled
	 */
	public static OverrideConfigEntity deserializePropertiesOverrideConfigEntity(InputStream inputStream) {
		OverrideConfigEntity overrideConfigEntity;
		JavaPropsSchema schema = JavaPropsSchema.emptySchema().withoutPathSeparator();
		try {
			Map<String, String> map = JavaPropsMapper.builder()
				.build()
				.readerFor(HashMap.class)
				.with(schema)
				.readValue(inputStream);
			overrideConfigEntity = OverrideConfigEntity.builder()
				.weasisPropertyEntities(map.keySet()
					.stream()
					.map(k -> WeasisPropertyEntity.builder().code(k).value(map.get(k)).defaultValue(map.get(k)).build())
					.toList())
				.build();
		}
		catch (JacksonException e) {
			throw new TechnicalException(
					"Issue when deserializing Properties OverrideConfigEntity InputStream:" + e.getMessage());
		}

		return overrideConfigEntity;
	}

	/**
	 * Read mapping minimal version from InputStream
	 * @param inputStream InputStream
	 * @return mapping minimal version from InputStream
	 */
	public static List<MinimalReleaseVersion> deserializeMinimalReleaseVersionsFromInputStream(
			InputStream inputStream) {
		try (inputStream) {
			ObjectMapper objectMapper = JsonMapper.builder()
				.propertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE)
				.build();

			// Retrieve the minimal release versions
			List<MinimalReleaseVersion> minimalReleaseVersions = objectMapper.readValue(inputStream,
					new TypeReference<>() {
					});

			// Clean versions without qualifier for release and minimal versions
			minimalReleaseVersions.forEach(MinimalReleaseVersion::cleaningQualifierForReleaseAndMinimalVersion);

			return minimalReleaseVersions;
		}
		catch (JacksonException | IOException e) {
			throw new TechnicalException(
					"Issue when trying to retrieve minimal release versions: %s".formatted(e.getMessage()));
		}
	}

}
