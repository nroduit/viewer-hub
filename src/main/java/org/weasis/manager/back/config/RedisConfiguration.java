/*
 * Copyright (c) 2022 Karnak Team and other contributors.
 *
 * This program and the accompanying materials are made available under the terms of the Eclipse
 * Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 * License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 */
package org.weasis.manager.back.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.Duration;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.weasis.manager.back.constant.CacheName;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.model.config.FelixWeasisConfigProperties;
import org.weasis.manager.back.model.manifest.Manifest;

/**
 * Configuration for the cache redis
 */
@Configuration
public class RedisConfiguration {

	/**
	 * Serializer for the manifest
	 * @param connectionFactory connection factory
	 * @return RedisTemplate for the manifest
	 */
	@Bean(name = "manifestRedisTemplate")
	public RedisTemplate<String, Manifest> manifestRedisTemplate(RedisConnectionFactory connectionFactory) {
		ObjectMapper objectMapper = new ObjectMapper().registerModule(new Jdk8Module())
				.registerModule(new JavaTimeModule());

		Jackson2JsonRedisSerializer<Manifest> serializer = new Jackson2JsonRedisSerializer<>(Manifest.class);
		serializer.setObjectMapper(objectMapper);
		RedisTemplate<String, Manifest> template = new RedisTemplate<>();
		template.setConnectionFactory(connectionFactory);
		template.setKeySerializer(new StringRedisSerializer());
		template.setValueSerializer(serializer);

		return template;
	}

	/**
	 * Serializer for the package version
	 * @param connectionFactory connection factory
	 * @return RedisTemplate for the package version
	 */
	@Bean(name = "packageVersionRedisTemplate")
	public RedisTemplate<String, PackageVersionEntity> packageVersionRedisTemplate(RedisConnectionFactory connectionFactory) {
		ObjectMapper objectMapper = new ObjectMapper().registerModule(new Jdk8Module())
				.registerModule(new JavaTimeModule());

		Jackson2JsonRedisSerializer<PackageVersionEntity> serializer = new Jackson2JsonRedisSerializer<>(PackageVersionEntity.class);
		serializer.setObjectMapper(objectMapper);

		RedisTemplate<String, PackageVersionEntity> template = new RedisTemplate<>();
		template.setConnectionFactory(connectionFactory);
		template.setKeySerializer(new StringRedisSerializer());
		template.setValueSerializer(serializer);
		return template;
	}

	/**
	 * Serializer for the Felix-Weasis configuration properties
	 * @param connectionFactory connection factory
	 * @return RedisTemplate for the Felix-Weasis configuration properties
	 */
	@Bean(name = "felixWeasisConfigPropertiesRedisTemplate")
	public RedisTemplate<String, FelixWeasisConfigProperties> felixWeasisConfigPropertiesRedisTemplate(RedisConnectionFactory connectionFactory) {
		ObjectMapper objectMapper = new ObjectMapper().registerModule(new Jdk8Module())
				.registerModule(new JavaTimeModule());

		Jackson2JsonRedisSerializer<FelixWeasisConfigProperties> serializer = new Jackson2JsonRedisSerializer<>(FelixWeasisConfigProperties.class);
		serializer.setObjectMapper(objectMapper);

		RedisTemplate<String, FelixWeasisConfigProperties> template = new RedisTemplate<>();
		template.setConnectionFactory(connectionFactory);
		template.setKeySerializer(new StringRedisSerializer());
		template.setValueSerializer(serializer);
		return template;
	}

	/**
	 * Configure cache names + ttl
	 * @return RedisCacheManagerBuilderCustomizer
	 */
	@Bean
	public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer() {
		return (builder) -> builder
				.withCacheConfiguration(CacheName.MANIFEST,
						RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofMinutes(5)))
				.withCacheConfiguration(CacheName.PACKAGE_VERSION,
						RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ZERO))
				.withCacheConfiguration(CacheName.FELIX_WEASIS_CONFIG_PROPERTIES,
						RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ZERO));
	}

}
