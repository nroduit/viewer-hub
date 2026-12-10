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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.viewer.hub.back.entity.ModuleEntity;
import org.viewer.hub.back.entity.PreferenceEntity;
import org.viewer.hub.back.entity.ProfileEntity;
import org.viewer.hub.back.entity.TargetEntity;
import org.viewer.hub.back.enums.TargetType;
import org.viewer.hub.back.model.WeasisModule;
import org.viewer.hub.back.repository.ModuleRepository;
import org.viewer.hub.back.repository.PreferenceRepository;
import org.viewer.hub.back.repository.ProfileRepository;
import org.viewer.hub.back.repository.TargetRepository;
import org.viewer.hub.back.service.ModuleService;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class WeasisModuleServiceImplTest {

	private final PreferenceRepository preferenceRepositoryMock = Mockito.mock(PreferenceRepository.class);

	private final ModuleRepository moduleRepositoryMock = Mockito.mock(ModuleRepository.class);

	private final ProfileRepository profileRepositoryMock = Mockito.mock(ProfileRepository.class);

	private final TargetRepository targetRepositoryMock = Mockito.mock(TargetRepository.class);

	private ModuleService moduleService;

	@BeforeEach
	public void setUp() {

		// Init data
		// Module
		ModuleEntity moduleEntity = new ModuleEntity();
		moduleEntity.setId(1L);
		moduleEntity.setName("ModuleEntity Name");
		// Profile
		ProfileEntity profile = new ProfileEntity();
		profile.setId(1L);
		profile.setName("Profile Name");
		// Preference
		PreferenceEntity preferenceEntity = new PreferenceEntity();
		preferenceEntity.setModule(moduleEntity);
		// Target
		TargetEntity targetEntity = new TargetEntity();
		targetEntity.setId(1L);
		targetEntity.setName("target");
		targetEntity.setType(TargetType.USER);

		// Mock repositories
		// Module
		Mockito.when(this.moduleRepositoryMock.findAll()).thenReturn(Collections.singletonList(moduleEntity));
		// Profile
		Mockito.when(this.profileRepositoryMock.resolveByName(Mockito.anyString())).thenReturn(Optional.of(profile));
		// Preference
		Mockito.when(this.preferenceRepositoryMock.findAll(Mockito.any(Specification.class)))
			.thenReturn(Collections.singletonList(preferenceEntity));
		// Target
		Mockito.when(this.targetRepositoryMock.findOptionalByNameIgnoreCase(Mockito.any(String.class)))
			.thenReturn(Optional.of(targetEntity));

		// Create service
		this.moduleService = new ModuleServiceImpl(this.preferenceRepositoryMock, this.moduleRepositoryMock,
				this.profileRepositoryMock, this.targetRepositoryMock);
	}

	/**
	 * Test to retrieve all modules
	 */
	@Test
	void readWeasisModulesTest() throws SQLException {
		// Call service
		List<WeasisModule> weasisModules = this.moduleService.readWeasisModules("user", "profileName");

		// Test results
		assertEquals(1, weasisModules.size());
		Mockito.verify(this.preferenceRepositoryMock, Mockito.times(1)).findAll(Mockito.any(Specification.class));
		Mockito.verify(this.profileRepositoryMock, Mockito.times(1)).resolveByName(Mockito.anyString());
		Mockito.verify(this.moduleRepositoryMock, Mockito.times(1)).findAll();
		Mockito.verify(this.targetRepositoryMock, Mockito.times(1)).findOptionalByNameIgnoreCase(Mockito.anyString());
		assertEquals(Long.valueOf(1), weasisModules.get(0).getId());
		assertEquals("ModuleEntity Name", weasisModules.get(0).getName());
	}

	/**
	 * Test method getAllModules
	 */
	@Test
	void retrieveAllModulesTest() {
		List<WeasisModule> modules = this.moduleService.retrieveAllModules();

		assertEquals(1, modules.size());
		assertEquals("ModuleEntity Name", modules.get(0).getName());
	}

	/**
	 * Test method createModule: name trimmed and saved, duplicate rejected
	 */
	@Test
	void createModuleTest() {
		Mockito.when(this.moduleRepositoryMock.existsByNameIgnoreCase("existing")).thenReturn(true);
		Mockito.when(this.moduleRepositoryMock.save(Mockito.any(ModuleEntity.class))).thenAnswer(invocation -> {
			ModuleEntity entity = invocation.getArgument(0);
			entity.setId(2L);
			return entity;
		});

		WeasisModule created = this.moduleService.createModule(" new-module ");

		assertEquals(Long.valueOf(2), created.getId());
		assertEquals("new-module", created.getName());
		assertThrows(IllegalArgumentException.class, () -> this.moduleService.createModule("existing"));
	}

	/**
	 * Test method updateModule: name updated, duplicate rejected
	 */
	@Test
	void updateModuleTest() {
		ModuleEntity module = new ModuleEntity();
		module.setId(1L);
		module.setName("old");
		Mockito.when(this.moduleRepositoryMock.findById(1L)).thenReturn(Optional.of(module));
		Mockito.when(this.moduleRepositoryMock.existsByNameIgnoreCaseAndIdNot("taken", 1L)).thenReturn(true);
		Mockito.when(this.moduleRepositoryMock.save(module)).thenReturn(module);

		assertThrows(IllegalArgumentException.class, () -> this.moduleService.updateModule(1L, "taken"));
		assertEquals("renamed", this.moduleService.updateModule(1L, "renamed").getName());
	}

	/**
	 * Test method deleteModule: refused when used, done otherwise
	 */
	@Test
	void deleteModuleTest() {
		Mockito.when(this.preferenceRepositoryMock.countByModuleId(1L)).thenReturn(1L);
		Mockito.when(this.preferenceRepositoryMock.countByModuleId(2L)).thenReturn(0L);

		assertThrows(IllegalStateException.class, () -> this.moduleService.deleteModule(1L));
		this.moduleService.deleteModule(2L);

		Mockito.verify(this.moduleRepositoryMock, Mockito.never()).deleteById(1L);
		Mockito.verify(this.moduleRepositoryMock, Mockito.times(1)).deleteById(2L);
	}

}
