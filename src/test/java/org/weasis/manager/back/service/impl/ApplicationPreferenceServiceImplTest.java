package org.weasis.manager.back.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.weasis.manager.back.entity.ModuleEntity;
import org.weasis.manager.back.entity.PreferenceEntity;
import org.weasis.manager.back.entity.ProfileEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.OperationType;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.repository.ModuleRepository;
import org.weasis.manager.back.repository.PreferenceRepository;
import org.weasis.manager.back.repository.ProfileRepository;
import org.weasis.manager.back.repository.TargetRepository;
import org.weasis.manager.back.service.ApplicationPreferenceService;

import java.sql.SQLException;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Disabled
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
		Mockito.when(moduleRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
		Mockito.when(moduleRepositoryMock.findByName(Mockito.anyString())).thenReturn(moduleEntity);
		Mockito.when(moduleRepositoryMock.findById(Mockito.anyLong())).thenReturn(Optional.of(moduleEntity));
		// Profile
		Mockito.when(profileRepositoryMock.findByName(Mockito.anyString())).thenReturn(profile);
		Mockito.when(profileRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
		Mockito.when(profileRepositoryMock.findById(Mockito.anyLong())).thenReturn(Optional.of(profile));
		// Preference
		Mockito.when(preferenceRepositoryMock.findAll(Mockito.any(Specification.class)))
			.thenReturn(Collections.singletonList(preferenceEntity));
		Mockito.when(preferenceRepositoryMock.save(Mockito.any())).thenReturn(null);
		Mockito.when(preferenceRepositoryMock.findOne(Mockito.any(Specification.class)))
			.thenReturn(Optional.of(preferenceEntity));
		Mockito.when(preferenceRepositoryMock.existsByTargetName(Mockito.anyString())).thenReturn(true);
		// Target
		Mockito.when(targetRepositoryMock.findOptionalByNameIgnoreCase(Mockito.anyString()))
			.thenReturn(Optional.of(targetEntity));
		Mockito.when(targetRepositoryMock.findByNameIgnoreCase(Mockito.anyString())).thenReturn(targetEntity);

		// Build the mocked target service
		applicationPreferenceService = new ApplicationPreferenceServiceImpl(preferenceRepositoryMock,
				profileRepositoryMock, moduleRepositoryMock, targetRepositoryMock);
	}

	/**
	 * Test method createWeasisPreferences
	 * <p>
	 * Expected: - check that the desired methods have been called (exist / find / save)
	 */
	@Test
	void createWeasisPreferencesTest() throws SQLException {

		// Call service
		applicationPreferenceService.createWeasisPreferences("user", "profileName", "moduleName", "preferences");

		// Test results
		Mockito.verify(moduleRepositoryMock, Mockito.times(1)).existsByName(Mockito.anyString());
		Mockito.verify(profileRepositoryMock, Mockito.times(1)).existsByName(Mockito.anyString());
		Mockito.verify(profileRepositoryMock, Mockito.times(1)).findByName(Mockito.anyString());
		Mockito.verify(moduleRepositoryMock, Mockito.times(1)).findByName(Mockito.anyString());
		Mockito.verify(preferenceRepositoryMock, Mockito.times(1)).save(Mockito.any());
	}

	/**
	 * Test method readWeasisPreferences
	 * <p>
	 * Expected: - check that the desired methods have been called
	 */
	@Test
	void readWeasisPreferencesTest() throws SQLException {
		// Call service
		String toTest = applicationPreferenceService.readWeasisPreferences("user", "profileName", "moduleName", true);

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
		OperationType toTest = applicationPreferenceService.updateWeasisPreferences("user", "profileName", "moduleName",
				"preferences");

		// Test results
		assertEquals(OperationType.UPDATE, toTest);
	}

}
