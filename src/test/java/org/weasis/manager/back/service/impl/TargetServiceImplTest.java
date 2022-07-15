package org.weasis.manager.back.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.model.ErrorMessage;
import org.weasis.manager.back.repository.GroupRepositoryTest;
import org.weasis.manager.back.repository.TargetRepository;
import org.weasis.manager.back.service.TargetService;

@ExtendWith(MockitoExtension.class)
class TargetServiceImplTest {

	private final TargetRepository targetRepositoryMock = Mockito.mock(TargetRepository.class);

	private TargetService targetService;

	@BeforeEach
	public void setUp() {
		// TargetEntity User
		TargetEntity targetUser = new TargetEntity();
		targetUser.setName("TargetUser");
		targetUser.setType(TargetType.USER);

		// TargetEntity Host
		TargetEntity targetHost = new TargetEntity();
		targetHost.setName("TargetHost");
		targetHost.setType(TargetType.HOST);

		// TargetEntity HostGroup
		TargetEntity targetHostGroup = new TargetEntity();
		targetHostGroup.setName("TargetHostgroup");
		targetHostGroup.setType(TargetType.HOST_GROUP);

		// TargetRepository behaviour
		Mockito.when(targetRepositoryMock.findByType(Mockito.eq(TargetType.USER)))
				.thenReturn(Collections.singletonList(targetUser));
		Mockito.when(targetRepositoryMock.findByType(Mockito.eq(TargetType.HOST)))
				.thenReturn(Collections.singletonList(targetHost));
		Mockito.when(targetRepositoryMock.findByNameIgnoreCase(Mockito.anyString())).thenReturn(targetHostGroup);
		Mockito.when(targetRepositoryMock.saveAll(Mockito.anyCollection()))
				.thenReturn(Arrays.asList(GroupRepositoryTest.buildTarget(true, 1L, "Test target", TargetType.HOST)));
		Mockito.when(targetRepositoryMock.findAllById(Mockito.anyList()))
				.thenReturn(Collections.singletonList(targetUser));
		Mockito.when(targetRepositoryMock.findByNameIgnoreCaseAndType(Mockito.anyString(), Mockito.eq(TargetType.USER)))
				.thenReturn(targetUser);
		Mockito.when(targetRepositoryMock.findByNameIgnoreCaseAndType(Mockito.anyString(), Mockito.eq(TargetType.HOST)))
				.thenReturn(targetHost);
		Mockito.when(targetRepositoryMock.findAll()).thenReturn(Collections.singletonList(targetHost));
		Mockito.when(targetRepositoryMock.existsByNameIgnoreCase(Mockito.anyString())).thenReturn(true);
		Mockito.when(targetRepositoryMock.findByNameContainingIgnoreCase(Mockito.anyString()))
				.thenReturn(Collections.singletonList(targetHost));
		Mockito.when(targetRepositoryMock.countByNameContainingIgnoreCase(Mockito.anyString())).thenReturn(1);

		// Build the mocked target service
		targetService = new TargetServiceImpl(targetRepositoryMock);
	}

	/**
	 * Test to retrieve all users in target repository by type User
	 */
	@Test
	void retrieveTargetsByTypeUserTest() {
		// Call service
		List<TargetEntity> users = targetService.retrieveTargetsByType(TargetType.USER);

		// Test results
		assertEquals(1, users.size());
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByType(Mockito.any());
		assertEquals("TARGETUSER", users.get(0).getName());
	}

	/**
	 * Test to retrieve all host in target repository by type Host
	 */
	@Test
	void retrieveTargetsByTypeHostTest() {
		// Call service
		List<TargetEntity> hosts = targetService.retrieveTargetsByType(TargetType.HOST);

		// Test results
		assertEquals(1, hosts.size());
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByType(Mockito.any());
		assertEquals("TARGETHOST", hosts.get(0).getName());
	}

	/**
	 * Test to retrieve all users in target repository by type User
	 */
	@Test
	void retrieveTargetByNameAndTypeUserTest() {
		// Call service
		TargetEntity user = targetService.retrieveTargetByNameAndType("name", TargetType.USER);

		// Test results
		assertNotNull(user);
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByNameIgnoreCaseAndType(Mockito.anyString(),
				Mockito.any(TargetType.class));
		assertEquals("TARGETUSER", user.getName());
	}

	/**
	 * Test to retrieve all host in target repository by type Host
	 */
	@Test
	void retrieveTargetByNameAndTypeHostTest() {
		// Call service
		TargetEntity host = targetService.retrieveTargetByNameAndType("name", TargetType.HOST);

		// Test results
		assertNotNull(host);
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByNameIgnoreCaseAndType(Mockito.anyString(),
				Mockito.any(TargetType.class));
		assertEquals("TARGETHOST", host.getName());
	}

	/**
	 * Test to retrieve target by name
	 */
	@Test
	void retrieveTargetByNameTest() {
		// Call service
		TargetEntity host = targetService.retrieveTargetByName("TargetHostgroup");

		// Test results
		assertNotNull(host);
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByNameIgnoreCase(Mockito.anyString());
		assertEquals("TARGETHOSTGROUP", host.getName());
	}

	/**
	 * Test create targets
	 */
	@Test
	void createTargetsTest() {
		// Init data
		List<TargetEntity> targetsTosave = new ArrayList<>();
		TargetEntity targetEntity = GroupRepositoryTest.buildTarget(false, null, "Test target", TargetType.HOST);
		targetsTosave.add(targetEntity);

		// Call service
		List<TargetEntity> targets = targetService.createTargets(targetsTosave);

		// Test results
		assertEquals(1, targets.size());
		assertEquals(Long.valueOf(1), targets.get(0).getId());
		assertEquals("TEST TARGET", targets.get(0).getName());
		assertEquals(TargetType.HOST, targets.get(0).getType());
	}

	/**
	 * Test targetExistsByNameAndType
	 * <p>
	 * Expected: repository existsByNameAndType has been called
	 */
	@Test
	void targetExistsByNameAndType() {
		// Call service
		targetService.targetExistsByNameAndType("targetName", TargetType.HOST);

		// Test call
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).existsByNameIgnoreCaseAndType(Mockito.anyString(),
				Mockito.any(TargetType.class));
	}

	/**
	 * Test containsAGroup
	 * <p>
	 * Expected: detect that the list contains a group
	 */
	@Test
	void containsAGroup() {

		// TargetEntity HostGroup
		TargetEntity targetHostGroup = new TargetEntity();
		targetHostGroup.setName("TargetHostgroup");
		targetHostGroup.setType(TargetType.HOST_GROUP);

		// Call service
		boolean toTest = targetService.containsAGroup(Collections.singletonList(targetHostGroup));

		// Test call
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByNameIgnoreCase(Mockito.anyString());
		assertTrue(toTest);
	}

	/**
	 * Case there is an error in the name of the group name / group name is empty / empty
	 * target list / wrong parameter in the targets Initial: Name of the target found by
	 * deserialization jackson is null
	 * <p>
	 * Expected: Error message: Association not done: wrong parameters
	 */
	@Test
	void checkParametersCreateAssociationCaseWrongParameters() {
		// Init data
		List<TargetEntity> targets = new ArrayList<>();
		// TargetEntity Host
		TargetEntity targetHost = new TargetEntity();
		targetHost.setName(null);
		targetHost.setType(TargetType.HOST);
		targets.add(targetHost);

		// Call service
		ResponseEntity<Object> toTest = targetService.checkParametersAssociation("createAssociation", targets,
				TargetType.HOST, Instant.now(), "created");

		// Test results
		assertEquals(HttpStatus.BAD_REQUEST, toTest.getStatusCode());
		assertEquals(new ErrorMessage("Associations not created: wrong parameters"), toTest.getBody());
	}

	/**
	 * Case group name does not exist in database Name of the group does not exist in DB
	 * <p>
	 * Expected: Error message: Association not done: group does not exist
	 */
	@Test
	void checkParametersCreateAssociationCaseGroupNameDoesNotExistInDb() {
		// Mock data
		Mockito.when(
				targetRepositoryMock.existsByNameIgnoreCaseAndType(Mockito.anyString(), Mockito.any(TargetType.class)))
				.thenReturn(false);

		// Init data
		List<TargetEntity> targets = new ArrayList<>();
		// TargetEntity Host
		TargetEntity targetHost = new TargetEntity();
		targetHost.setName("host");
		targetHost.setType(TargetType.HOST);
		targets.add(targetHost);

		// Call service
		ResponseEntity<Object> toTest = targetService.checkParametersAssociation("createAssociation", targets,
				TargetType.HOST, Instant.now(), "created");

		// Test results
		assertEquals(HttpStatus.BAD_REQUEST, toTest.getStatusCode());
		assertEquals(new ErrorMessage("Associations not created: group does not exist"), toTest.getBody());
	}

	/**
	 * Case there is one of the target which is a group
	 * <p>
	 * Expected: Error message: Association not done: one of the member is a group
	 */
	@Test
	void checkParametersCreateAssociationCaseTargetsContainGroup() {
		// Mock data
		Mockito.when(
				targetRepositoryMock.existsByNameIgnoreCaseAndType(Mockito.anyString(), Mockito.any(TargetType.class)))
				.thenReturn(true);

		// Init data
		List<TargetEntity> targets = new ArrayList<>();
		// TargetEntity Host
		TargetEntity targetHost = new TargetEntity();
		targetHost.setName("host");
		targetHost.setType(TargetType.HOST);
		targets.add(targetHost);

		// Call service
		ResponseEntity<Object> toTest = targetService.checkParametersAssociation("createAssociation", targets,
				TargetType.HOST, Instant.now(), "created");

		// Test results
		assertEquals(HttpStatus.BAD_REQUEST, toTest.getStatusCode());
		assertEquals(new ErrorMessage("Associations not created: one of the member is a group"), toTest.getBody());
	}

	/**
	 * Case there is one of the target which does not exist
	 * <p>
	 * Expected: Error message: Association not done: one of the member does not exist
	 */
	@Test
	void checkParametersCreateAssociationCaseMemberDoesNotExist() {

		// Init data
		List<TargetEntity> targets = new ArrayList<>();
		// TargetEntity Host
		TargetEntity targetHost = new TargetEntity();
		targetHost.setName("host");
		targetHost.setType(TargetType.HOST);
		targets.add(targetHost);

		// Mock data
		Mockito.when(targetRepositoryMock.existsByNameIgnoreCaseAndType(Mockito.anyString(),
				Mockito.eq(TargetType.HOST_GROUP))).thenReturn(true);
		Mockito.when(targetRepositoryMock.findByNameIgnoreCase(Mockito.anyString())).thenReturn(targetHost);
		Mockito.when(
				targetRepositoryMock.existsByNameIgnoreCaseAndType(Mockito.anyString(), Mockito.eq(TargetType.HOST)))
				.thenReturn(false);

		// Call service
		ResponseEntity<Object> toTest = targetService.checkParametersAssociation("createAssociation", targets,
				TargetType.HOST, Instant.now(), "created");

		// Test results
		assertEquals(HttpStatus.BAD_REQUEST, toTest.getStatusCode());
		assertEquals(new ErrorMessage(
				"Associations not created: one of the member does not exist or does not have the correct target type:HOST"),
				toTest.getBody());
	}

	/**
	 * Case no error
	 * <p>
	 * Expected: should return null
	 */
	@Test
	void checkParametersCreateAssociationCaseNoError() {

		// Init data
		List<TargetEntity> targets = new ArrayList<>();
		// TargetEntity Host
		TargetEntity targetHost = new TargetEntity();
		targetHost.setName("host");
		targetHost.setType(TargetType.HOST);
		targets.add(targetHost);

		// Mock data
		Mockito.when(targetRepositoryMock.existsByNameIgnoreCaseAndType(Mockito.anyString(),
				Mockito.eq(TargetType.HOST_GROUP))).thenReturn(true);
		Mockito.when(targetRepositoryMock.findByNameIgnoreCase(Mockito.anyString())).thenReturn(targetHost);
		Mockito.when(
				targetRepositoryMock.existsByNameIgnoreCaseAndType(Mockito.anyString(), Mockito.eq(TargetType.HOST)))
				.thenReturn(true);

		// Call service
		ResponseEntity<Object> toTest = targetService.checkParametersAssociation("createAssociation", targets,
				TargetType.HOST, Instant.now(), "created");

		// Test results
		assertNull(toTest);
	}

	/**
	 * Test method checkParametersDeleteTarget: case wrong parameters
	 * <p>
	 * Expected: - Bad request - Error message
	 */
	@Test
	void checkParametersDeleteTargetCaseWrongParametersTest() {
		// Init data
		Instant tStart = Instant.now();

		// Call service
		ResponseEntity<Object> responseEntity = targetService.checkParametersDeleteTarget("", tStart);

		// Test results
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals(new ErrorMessage("Delete not done: wrong parameters"), responseEntity.getBody());
	}

	/**
	 * Test method checkParametersDeleteTarget: case target not existing
	 * <p>
	 * Expected: - Bad request - Error message
	 */
	@Test
	void checkParametersDeleteTargetCaseTargetNotExistingTest() {
		// Init data
		Instant tStart = Instant.now();

		// Mock data
		Mockito.when(targetRepositoryMock.existsByNameIgnoreCase(Mockito.anyString())).thenReturn(false);

		// Call service
		ResponseEntity<Object> responseEntity = targetService.checkParametersDeleteTarget("launchPrefered", tStart);

		// Test results
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals(new ErrorMessage("Delete not done: target not existing"), responseEntity.getBody());
	}

	/**
	 * Test method checkParametersDeleteTarget: case no error
	 * <p>
	 * Expected: - return null
	 */
	@Test
	void checkParameterDeleteLaunchPreferedCaseNoErrorTest() {
		// Init data
		Instant tStart = Instant.now();

		// Mock data
		Mockito.when(targetRepositoryMock.existsByNameIgnoreCase(Mockito.anyString())).thenReturn(true);

		// Call service
		ResponseEntity<Object> responseEntity = targetService.checkParametersDeleteTarget("launchPreferedName", tStart);

		// Test results
		assertNull(responseEntity);
	}

	/**
	 * Test method deleteTarget
	 * <p>
	 * Expected: Delete has been called
	 */
	@Test
	void deleteTargetTest() {

		// call service
		targetService.deleteTarget(new TargetEntity());

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).delete(Mockito.any());
	}

	/**
	 * Test method retrieveTargetsByIds
	 * <p>
	 * Expected: Mocked entities have been found
	 */
	@Test
	void retrieveTargetsByIdsTest() {
		// call service
		List<TargetEntity> targetEntities = targetService.retrieveTargetsByIds(Arrays.asList(1L, 2L));

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findAllById(Mockito.any());
		assertEquals(1, targetEntities.size());
	}

	/**
	 * Test method retrieveTargets
	 * <p>
	 * Expected: Repository findAll has been called
	 */
	@Test
	void retrieveTargetsTest() {
		// call service
		List<TargetEntity> targetEntities = targetService.retrieveTargets();

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findAll();
		assertEquals(1, targetEntities.size());
	}

	/**
	 * Test method targetExistsByName
	 * <p>
	 * Expected: Repository existsByNameIgnoreCase has been called
	 */
	@Test
	void targetExistsByNameTest() {
		// call service
		boolean exists = targetService.targetExistsByName("Test");

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).existsByNameIgnoreCase(Mockito.anyString());
		assertTrue(exists);
	}

	/**
	 * Test method retrieveTargetsContainingName
	 * <p>
	 * Expected: Repository findByNameContainingIgnoreCase has been called
	 */
	@Test
	void retrieveTargetsContainingNameTest() {
		// call service
		List<TargetEntity> targetEntities = targetService.retrieveTargetsContainingName("Test");

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByNameContainingIgnoreCase(Mockito.anyString());
		assertEquals(1, targetEntities.size());
	}

	/**
	 * Test method countTargetsContainingName
	 * <p>
	 * Expected: Repository countByNameContainingIgnoreCase has been called
	 */
	@Test
	void countTargetsContainingNameTest() {
		// call service
		int count = targetService.countTargetsContainingName("Test");

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).countByNameContainingIgnoreCase(Mockito.anyString());
		assertEquals(1, count);
	}

	/**
	 * Test method retrieveTargets: case no filter belongToMemberOf and Target Name,
	 * target type empty
	 * <p>
	 * Expected: Find all has been called
	 */
	@Test
	void retrieveTargetsTestCaseFindAll() {

		// call service
		targetService.retrieveTargets(false, new HashSet<>(), null, null, PageRequest.of(0, 3));

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findAll(Mockito.any(Pageable.class));
	}

	/**
	 * Test method retrieveTargets: case findByNameContainingIgnoreCase
	 * <p>
	 * Expected: findByNameContainingIgnoreCase has been called
	 */
	@Test
	void retrieveTargetsTestCaseFindByNameContainingIgnoreCase() {

		// call service
		targetService.retrieveTargets(false, new HashSet<>(), "Test", null, PageRequest.of(0, 3));

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByNameContainingIgnoreCase(Mockito.anyString(),
				Mockito.any(Pageable.class));
	}

	/**
	 * Test method retrieveTargets: case findByNameContainingIgnoreCaseAndType
	 * <p>
	 * Expected: findByNameContainingIgnoreCaseAndType has been called
	 */
	@Test
	void retrieveTargetsTestCaseFindByNameContainingIgnoreCaseAndType() {

		// call service
		targetService.retrieveTargets(false, new HashSet<>(), "Test", TargetType.USER, PageRequest.of(0, 3));

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByNameContainingIgnoreCaseAndType(
				Mockito.anyString(), Mockito.any(TargetType.class), Mockito.any(Pageable.class));
	}

	/**
	 * Test method retrieveTargets: case findByIdIn
	 * <p>
	 * Expected: findByIdIn has been called
	 */
	@Test
	void retrieveTargetsTestCaseFindByIdIn() {

		// call service
		targetService.retrieveTargets(true, new HashSet<>(Collections.singletonList(1L)), null, null,
				PageRequest.of(0, 3));

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByIdIn(Mockito.anySet(),
				Mockito.any(Pageable.class));
	}

	/**
	 * Test method retrieveTargets: case findByNameContainingIgnoreCaseAndIdIn
	 * <p>
	 * Expected: findByNameContainingIgnoreCaseAndIdIn has been called
	 */
	@Test
	void retrieveTargetsTestCaseFindByNameContainingIgnoreCaseAndIdIn() {

		// call service
		targetService.retrieveTargets(true, new HashSet<>(Collections.singletonList(1L)), "Test", null,
				PageRequest.of(0, 3));

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByNameContainingIgnoreCaseAndIdIn(
				Mockito.anyString(), Mockito.anySet(), Mockito.any(Pageable.class));
	}

	/**
	 * Test method retrieveTargets: case findByNameContainingIgnoreCaseAndTypeAndIdIn
	 * <p>
	 * Expected: findByNameContainingIgnoreCaseAndTypeAndIdIn has been called
	 */
	@Test
	void retrieveTargetsTestCaseFindByNameContainingIgnoreCaseAndTypeAndIdIn() {

		// call service
		targetService.retrieveTargets(true, new HashSet<>(Collections.singletonList(1L)), "Test", TargetType.USER,
				PageRequest.of(0, 3));

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByNameContainingIgnoreCaseAndTypeAndIdIn(
				Mockito.anyString(), Mockito.any(TargetType.class), Mockito.anySet(), Mockito.any(Pageable.class));
	}

	/**
	 * Test method countTargetEntities: case no filter belongToMemberOf and Target Name,
	 * target type empty
	 * <p>
	 * Expected: Count has been called
	 */
	@Test
	void countTargetEntitiesTestCaseCount() {

		// call service
		targetService.countTargetEntities(false, new HashSet<>(), null, null);

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).count();
	}

	/**
	 * Test method countTargetEntities: case countByNameContainingIgnoreCase
	 * <p>
	 * Expected: countByNameContainingIgnoreCase has been called
	 */
	@Test
	void countTargetEntitiesTestCaseCountByNameContainingIgnoreCase() {

		// call service
		targetService.countTargetEntities(false, new HashSet<>(), "Test", null);

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).countByNameContainingIgnoreCase(Mockito.anyString());
	}

	/**
	 * Test method countTargetEntities: case countByNameContainingIgnoreCaseAndType
	 * <p>
	 * Expected: countByNameContainingIgnoreCaseAndType has been called
	 */
	@Test
	void countTargetEntitiesTestCaseCountByNameContainingIgnoreCaseAndType() {

		// call service
		targetService.countTargetEntities(false, new HashSet<>(), "Test", TargetType.USER);

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1))
				.countByNameContainingIgnoreCaseAndType(Mockito.anyString(), Mockito.any(TargetType.class));
	}

	/**
	 * Test method countTargetEntities: case countByIdIn
	 * <p>
	 * Expected: countByIdIn has been called
	 */
	@Test
	void countTargetEntitiesTestCaseFindByIdIn() {

		// call service
		targetService.countTargetEntities(true, new HashSet<>(Collections.singletonList(1L)), null, null);

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).countByIdIn(Mockito.anySet());
	}

	/**
	 * Test method countTargetEntities: case countByNameContainingIgnoreCaseAndIdIn
	 * <p>
	 * Expected: countByNameContainingIgnoreCaseAndIdIn has been called
	 */
	@Test
	void countTargetEntitiesTestCaseCountByNameContainingIgnoreCaseAndIdIn() {

		// call service
		targetService.countTargetEntities(true, new HashSet<>(Collections.singletonList(1L)), "Test", null);

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1))
				.countByNameContainingIgnoreCaseAndIdIn(Mockito.anyString(), Mockito.anySet());
	}

	/**
	 * Test method countTargetEntities: case countByNameContainingIgnoreCaseAndTypeAndIdIn
	 * <p>
	 * Expected: countByNameContainingIgnoreCaseAndTypeAndIdIn has been called
	 */
	@Test
	void countTargetEntitiesTestCaseCountByNameContainingIgnoreCaseAndTypeAndIdIn() {

		// call service
		targetService.countTargetEntities(true, new HashSet<>(Collections.singletonList(1L)), "Test", TargetType.USER);

		// Test result
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).countByNameContainingIgnoreCaseAndTypeAndIdIn(
				Mockito.anyString(), Mockito.any(TargetType.class), Mockito.anySet());
	}

}
