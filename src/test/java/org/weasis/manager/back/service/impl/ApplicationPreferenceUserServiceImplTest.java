package org.weasis.manager.back.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.weasis.manager.back.entity.PreferenceEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.repository.PreferenceRepository;
import org.weasis.manager.back.service.ApplicationPreferenceUserService;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@Disabled
@ExtendWith(MockitoExtension.class)
class ApplicationPreferenceUserServiceImplTest {

	// Repositories
	private final PreferenceRepository preferenceRepositoryMock = Mockito.mock(PreferenceRepository.class);

	private ApplicationPreferenceUserService applicationPreferenceUserService;

	@BeforeEach
	public void setUp() {

		// Mock repositories
		TargetEntity targetEntity = new TargetEntity();
		targetEntity.setId(1L);
		targetEntity.setName("username");
		targetEntity.setType(TargetType.USER);
		PreferenceEntity preferenceEntity = new PreferenceEntity();
		preferenceEntity.setTarget(targetEntity);

		Mockito.when(preferenceRepositoryMock.findAll()).thenReturn(Collections.singletonList(preferenceEntity));

		// Build mocked service
		applicationPreferenceUserService = new ApplicationPreferenceUserServiceImpl(preferenceRepositoryMock);
	}

	/**
	 * Test readAllUsers
	 */
	@Test
	void readAllUsersTest() throws SQLException {
		// Call service
		List<TargetEntity> users = applicationPreferenceUserService.readAllUsers();

		// Test results
		assertEquals(1, users.size());
		verify(preferenceRepositoryMock, Mockito.times(1)).findAll();
		assertEquals("USERNAME", users.get(0).getName());
	}

}
