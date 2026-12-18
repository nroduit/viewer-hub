/*
 *  Copyright (c) 2022-2025 Weasis Team and other contributors.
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
import org.viewer.hub.back.entity.PreferenceEntity;
import org.viewer.hub.back.entity.ProfileEntity;
import org.viewer.hub.back.model.WeasisProfile;
import org.viewer.hub.back.repository.PreferenceRepository;
import org.viewer.hub.back.repository.ProfileRepository;
import org.viewer.hub.back.service.ProfileService;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class WeasisProfileServiceImplTest {

	// Repositories
	private final ProfileRepository profileRepositoryMock = Mockito.mock(ProfileRepository.class);

	private final PreferenceRepository preferenceRepositoryMock = Mockito.mock(PreferenceRepository.class);

	// Service
	private ProfileService profileService;

	@BeforeEach
	public void setUp() {
		// Init data
		// Profile
		ProfileEntity profile = new ProfileEntity();
		profile.setId(1L);
		profile.setName("Profile Name");

		// Preference
		PreferenceEntity preferenceEntity = new PreferenceEntity();
		preferenceEntity.setProfile(profile);

		// Mock repositories
		// Profile
		Mockito.when(this.preferenceRepositoryMock.findByTargetName(Mockito.anyString()))
			.thenReturn(Collections.singletonList(preferenceEntity));
		Mockito.when(this.profileRepositoryMock.findAll()).thenReturn(Collections.singletonList(profile));

		// Build mocked service
		this.profileService = new ProfileServiceImpl(this.profileRepositoryMock, this.preferenceRepositoryMock);
	}

	/**
	 * Test readProfiles method
	 * <p>
	 * Expected: retrieve the mocked WeasisProfile
	 */
	@Test
	void readProfilesTest() throws SQLException {
		// Call service
		List<WeasisProfile> weasisProfiles = this.profileService.readProfiles("user");

		// Test results
		assertEquals(1, weasisProfiles.size());
		Mockito.verify(this.preferenceRepositoryMock, Mockito.times(1)).findByTargetName(Mockito.anyString());
		assertEquals(Long.valueOf(1), weasisProfiles.get(0).getId());
		assertEquals("Profile Name", weasisProfiles.get(0).getName());
	}

	/**
	 * Test method getAllProfiles
	 *
	 * Expected: retrieve the mocked WeasisProfile
	 */
	@Test
	void retrieveAllProfilesTest() throws SQLException {
		// Call service
		List<WeasisProfile> profiles = this.profileService.retrieveAllProfiles();

		// Test results
		assertEquals(1, profiles.size());
		Mockito.verify(this.profileRepositoryMock, Mockito.times(1)).findAll();
		assertEquals(Long.valueOf(1), profiles.get(0).getId());
		assertEquals("Profile Name", profiles.get(0).getName());
	}

	/**
	 * Test method createProfile: name trimmed and saved
	 */
	@Test
	void createProfileTest() {
		Mockito.when(this.profileRepositoryMock.save(Mockito.any(ProfileEntity.class))).thenAnswer(invocation -> {
			ProfileEntity entity = invocation.getArgument(0);
			entity.setId(2L);
			return entity;
		});

		WeasisProfile created = this.profileService.createProfile("  new-profile  ");

		assertEquals(Long.valueOf(2), created.getId());
		assertEquals("new-profile", created.getName());
	}

	/**
	 * Test method createProfile with an existing or blank name: rejected
	 */
	@Test
	void createProfileInvalidNameTest() {
		Mockito.when(this.profileRepositoryMock.existsByNameIgnoreCase("existing")).thenReturn(true);

		assertThrows(IllegalArgumentException.class, () -> this.profileService.createProfile("existing"));
		assertThrows(IllegalArgumentException.class, () -> this.profileService.createProfile("  "));
		Mockito.verify(this.profileRepositoryMock, Mockito.never()).save(Mockito.any());
	}

	/**
	 * Test method updateProfile: name updated
	 */
	@Test
	void updateProfileTest() {
		ProfileEntity profile = new ProfileEntity();
		profile.setId(1L);
		profile.setName("old");
		Mockito.when(this.profileRepositoryMock.findById(1L)).thenReturn(Optional.of(profile));
		Mockito.when(this.profileRepositoryMock.existsByNameIgnoreCaseAndIdNot("renamed", 1L)).thenReturn(false);
		Mockito.when(this.profileRepositoryMock.save(profile)).thenReturn(profile);

		WeasisProfile updated = this.profileService.updateProfile(1L, "renamed");

		assertEquals("renamed", updated.getName());
	}

	/**
	 * Test method deleteProfile: refused when used, done otherwise
	 */
	@Test
	void deleteProfileTest() {
		Mockito.when(this.preferenceRepositoryMock.countByProfileId(1L)).thenReturn(3L);
		Mockito.when(this.preferenceRepositoryMock.countByProfileId(2L)).thenReturn(0L);

		assertThrows(IllegalStateException.class, () -> this.profileService.deleteProfile(1L));
		this.profileService.deleteProfile(2L);

		Mockito.verify(this.profileRepositoryMock, Mockito.never()).deleteById(1L);
		Mockito.verify(this.profileRepositoryMock, Mockito.times(1)).deleteById(2L);
	}

}
