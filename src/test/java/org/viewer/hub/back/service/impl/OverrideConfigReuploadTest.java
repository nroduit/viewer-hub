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

package org.viewer.hub.back.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.viewer.hub.back.config.properties.MicroDicomConfigurationProperties;
import org.viewer.hub.back.config.properties.SlicerConfigurationProperties;
import org.viewer.hub.back.config.properties.WeasisConfigurationProperties;
import org.viewer.hub.back.entity.LaunchConfigEntity;
import org.viewer.hub.back.entity.OverrideConfigEntity;
import org.viewer.hub.back.entity.OverrideConfigEntityPK;
import org.viewer.hub.back.entity.PackageVersionEntity;
import org.viewer.hub.back.entity.TargetEntity;
import org.viewer.hub.back.entity.WeasisPropertyEntity;
import org.viewer.hub.back.enums.TargetType;
import org.viewer.hub.back.repository.LaunchConfigRepository;
import org.viewer.hub.back.repository.OverrideConfigRepository;
import org.viewer.hub.back.repository.PackageVersionRepository;
import org.viewer.hub.back.repository.TargetRepository;
import org.viewer.hub.back.repository.WeasisPropertyRepository;
import org.viewer.hub.back.service.OverrideConfigService;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A version published again under a new build id keeps the key of its configuration:
 * every property of the new build must replace the ones of the previous build.
 */
@DataJpaTest
@Import(OverrideConfigServiceImpl.class)
// No transaction around a test: each call commits, as it does when packages are refreshed
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class OverrideConfigReuploadTest {

	@Autowired
	private PackageVersionRepository packageVersionRepository;

	@Autowired
	private LaunchConfigRepository launchConfigRepository;

	@Autowired
	private TargetRepository targetRepository;

	@Autowired
	private OverrideConfigRepository overrideConfigRepository;

	@Autowired
	private WeasisPropertyRepository weasisPropertyRepository;

	@MockitoBean
	private ClientRegistrationRepository clientRegistrationRepository;

	@MockitoBean
	private WeasisConfigurationProperties weasisConfigurationProperties;

	@MockitoBean
	private SlicerConfigurationProperties slicerConfigurationProperties;

	@MockitoBean
	private MicroDicomConfigurationProperties microDicomConfigurationProperties;

	@Autowired
	private OverrideConfigService service;

	private PackageVersionEntity packageVersion;

	private LaunchConfigEntity launchConfig;

	private TargetEntity target;

	@BeforeEach
	void setUp() {
		this.weasisPropertyRepository.deleteAllInBatch();
		this.overrideConfigRepository.deleteAllInBatch();
		PackageVersionEntity version = new PackageVersionEntity();
		version.setVersionNumber("5.0.0");
		version.setQualifier("-SNAPSHOT");
		this.packageVersion = this.packageVersionRepository.saveAndFlush(version);
		LaunchConfigEntity config = new LaunchConfigEntity();
		config.setName("default");
		this.launchConfig = this.launchConfigRepository.saveAndFlush(config);
		TargetEntity group = new TargetEntity();
		group.setName("DEFAULT");
		group.setType(TargetType.DEFAULT);
		this.target = this.targetRepository.saveAndFlush(group);
	}

	private OverrideConfigEntity configOfBuild(String buildId, int properties) {
		OverrideConfigEntity config = new OverrideConfigEntity();
		config.setOverrideConfigEntityPK(OverrideConfigEntityPK.builder()
			.packageVersionId(this.packageVersion.getId())
			.launchConfigId(this.launchConfig.getId())
			.targetId(this.target.getId())
			.build());
		config.setPackageVersion(this.packageVersion);
		config.setLaunchConfig(this.launchConfig);
		config.setTarget(this.target);
		config.setBuildId(buildId);
		List<WeasisPropertyEntity> list = new ArrayList<>();
		for (int i = 0; i < properties; i++) {
			list.add(WeasisPropertyEntity.builder().code("weasis.key." + i).value(buildId + "-" + i).build());
		}
		config.setWeasisPropertyEntities(list);
		return config;
	}

	private List<String> storedValues() {
		return this.weasisPropertyRepository.findAll().stream().map(WeasisPropertyEntity::getValue).sorted().toList();
	}

	@Test
	void should_keepEveryProperty_when_aVersionIsPublishedAgainUnderANewBuildId() {
		this.service.saveAll(Set.of(configOfBuild("a", 5)));
		assertEquals(List.of("a-0", "a-1", "a-2", "a-3", "a-4"), storedValues());

		this.service.saveAll(Set.of(configOfBuild("b", 5)));
		assertEquals(List.of("b-0", "b-1", "b-2", "b-3", "b-4"), storedValues());

		this.service.saveAll(Set.of(configOfBuild("c", 6)));
		assertEquals(List.of("c-0", "c-1", "c-2", "c-3", "c-4", "c-5"), storedValues());
	}

}
