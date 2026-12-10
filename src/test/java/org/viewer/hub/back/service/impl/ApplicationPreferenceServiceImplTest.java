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
import org.viewer.hub.back.enums.OperationType;
import org.viewer.hub.back.enums.TargetType;
import org.viewer.hub.back.repository.ModuleRepository;
import org.viewer.hub.back.repository.PreferenceRepository;
import org.viewer.hub.back.repository.ProfileRepository;
import org.viewer.hub.back.repository.TargetRepository;
import org.viewer.hub.back.service.ApplicationPreferenceService;

import java.sql.SQLException;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class ApplicationPreferenceServiceImplTest {

	private final PreferenceRepository preferenceRepositoryMock = Mockito.mock(PreferenceRepository.class);

	private final ModuleRepository moduleRepositoryMock = Mockito.mock(ModuleRepository.class);

	private final ProfileRepository profileRepositoryMock = Mockito.mock(ProfileRepository.class);

	private final TargetRepository targetRepositoryMock = Mockito.mock(TargetRepository.class);

	ApplicationPreferenceService applicationPreferenceService;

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
		preferenceEntity.setId(1L);
		preferenceEntity.setModule(moduleEntity);
		preferenceEntity.setContent("Content");
		// Target
		TargetEntity targetEntity = new TargetEntity();
		targetEntity.setName("targetEntity");
		targetEntity.setType(TargetType.USER);
		targetEntity.setId(1L);

		// Mock repositories
		// Module
		Mockito.when(this.moduleRepositoryMock.resolveByName(Mockito.anyString()))
			.thenReturn(Optional.of(moduleEntity));
		Mockito.when(this.moduleRepositoryMock.findById(Mockito.anyLong())).thenReturn(Optional.of(moduleEntity));
		// Profile
		Mockito.when(this.profileRepositoryMock.resolveByName(Mockito.anyString())).thenReturn(Optional.of(profile));
		Mockito.when(this.profileRepositoryMock.findById(Mockito.anyLong())).thenReturn(Optional.of(profile));
		// Preference
		Mockito.when(this.preferenceRepositoryMock.findAll(Mockito.any(Specification.class)))
			.thenReturn(Collections.singletonList(preferenceEntity));
		Mockito.when(this.preferenceRepositoryMock.save(Mockito.any())).thenReturn(null);
		Mockito.when(this.preferenceRepositoryMock.findOne(Mockito.any(Specification.class)))
			.thenReturn(Optional.of(preferenceEntity));
		Mockito.when(this.preferenceRepositoryMock.existsByTargetName(Mockito.anyString())).thenReturn(true);
		// Target
		Mockito.when(this.targetRepositoryMock.findOptionalByNameIgnoreCase(Mockito.anyString()))
			.thenReturn(Optional.of(targetEntity));

		// Build the mocked target service
		this.applicationPreferenceService = new ApplicationPreferenceServiceImpl(this.preferenceRepositoryMock,
				this.profileRepositoryMock, this.moduleRepositoryMock, this.targetRepositoryMock);
	}

	/**
	 * Test method createWeasisPreferences
	 * <p>
	 * Expected: - check that the desired methods have been called (exist / find / save)
	 */
	@Test
	void createWeasisPreferencesTest() throws SQLException {

		// Call service
		this.applicationPreferenceService.createWeasisPreferences("user", "profileName", "moduleName", "preferences");

		// Test results
		Mockito.verify(this.moduleRepositoryMock, Mockito.times(1)).resolveByName(Mockito.anyString());
		Mockito.verify(this.profileRepositoryMock, Mockito.times(1)).resolveByName(Mockito.anyString());
		Mockito.verify(this.preferenceRepositoryMock, Mockito.times(1)).save(Mockito.any());
	}

	/**
	 * Test method readWeasisPreferences
	 * <p>
	 * Expected: - check that the desired methods have been called
	 */
	@Test
	void readWeasisPreferencesTest() throws SQLException {
		// Call service
		String toTest = this.applicationPreferenceService.readWeasisPreferences("user", "profileName", "moduleName",
				true);

		// Test results
		assertEquals("Content", toTest);
	}

	/**
	 * Test method updateWeasisPreferences
	 * <p>
	 * Expected: - check that the desired methods have been called
	 */
	@Test
	void updateWeasisPreferencesTest() throws SQLException {
		// Call service
		OperationType toTest = this.applicationPreferenceService.updateWeasisPreferences("user", "profileName",
				"moduleName", "preferences");

		// Test results
		assertEquals(OperationType.UPDATE, toTest);
	}

	/**
	 * Test method updateWeasisPreferences with profile/module names differing only by
	 * case from existing ones
	 * <p>
	 * Expected: no new profile/module created (no case-insensitive duplicate)
	 */
	@Test
	void updateWeasisPreferencesCaseInsensitiveTest() throws SQLException {
		// Call service
		this.applicationPreferenceService.updateWeasisPreferences("user", "PROFILE NAME", "MODULE NAME", "preferences");

		// Test results
		Mockito.verify(this.profileRepositoryMock, Mockito.never()).save(Mockito.any());
		Mockito.verify(this.moduleRepositoryMock, Mockito.never()).save(Mockito.any());
	}

	/**
	 * Test method updateWeasisPreferences with unknown profile/module names
	 * <p>
	 * Expected: profile and module created
	 */
	@Test
	void updateWeasisPreferencesCreatesProfileAndModuleTest() throws SQLException {
		Mockito.when(this.moduleRepositoryMock.resolveByName("new-module")).thenReturn(Optional.empty());
		Mockito.when(this.profileRepositoryMock.resolveByName("new-profile")).thenReturn(Optional.empty());

		// Call service
		this.applicationPreferenceService.updateWeasisPreferences("user", "new-profile", "new-module", "preferences");

		// Test results
		Mockito.verify(this.profileRepositoryMock, Mockito.times(1)).save(Mockito.any());
		Mockito.verify(this.moduleRepositoryMock, Mockito.times(1)).save(Mockito.any());
	}

}
