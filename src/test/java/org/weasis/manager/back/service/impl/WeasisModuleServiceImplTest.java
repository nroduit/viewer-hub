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
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.model.WeasisModule;
import org.weasis.manager.back.repository.ModuleRepository;
import org.weasis.manager.back.repository.PreferenceRepository;
import org.weasis.manager.back.repository.ProfileRepository;
import org.weasis.manager.back.repository.TargetRepository;
import org.weasis.manager.back.service.ModuleService;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Disabled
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
		Mockito.when(moduleRepositoryMock.findAll()).thenReturn(Collections.singletonList(moduleEntity));
		// Profile
		Mockito.when(profileRepositoryMock.findByName(Mockito.anyString())).thenReturn(profile);
		// Preference
		Mockito.when(preferenceRepositoryMock.findAll(Mockito.any(Specification.class)))
			.thenReturn(Collections.singletonList(preferenceEntity));
		// Target
		Mockito.when(targetRepositoryMock.findByNameIgnoreCase(Mockito.any(String.class))).thenReturn(targetEntity);

		// Create service
		moduleService = new ModuleServiceImpl(preferenceRepositoryMock, moduleRepositoryMock, profileRepositoryMock,
				targetRepositoryMock);
	}

	/**
	 * Test to retrieve all modules
	 */
	@Test
	void readWeasisModulesTest() throws SQLException {
		// Call service
		List<WeasisModule> weasisModules = moduleService.readWeasisModules("user", "profileName");

		// Test results
		assertEquals(1, weasisModules.size());
		Mockito.verify(preferenceRepositoryMock, Mockito.times(1)).findAll(Mockito.any(Specification.class));
		Mockito.verify(profileRepositoryMock, Mockito.times(1)).findByName(Mockito.anyString());
		Mockito.verify(moduleRepositoryMock, Mockito.times(1)).findAll();
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByNameIgnoreCase(Mockito.anyString());
		assertEquals(Long.valueOf(1), weasisModules.get(0).getId());
		assertEquals("ModuleEntity Name", weasisModules.get(0).getName());
	}

}
