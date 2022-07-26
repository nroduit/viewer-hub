package org.weasis.manager.back.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.weasis.manager.back.entity.GroupEntity;
import org.weasis.manager.back.entity.GroupEntityPK;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.LaunchEntity;
import org.weasis.manager.back.entity.LaunchEntityPK;
import org.weasis.manager.back.entity.LaunchPreferredEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.PreferredType;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.model.ErrorMessage;
import org.weasis.manager.back.model.LaunchPreference;
import org.weasis.manager.back.model.LaunchPreferencesData;
import org.weasis.manager.back.model.WeasisConfig;
import org.weasis.manager.back.repository.GroupRepositoryTest;
import org.weasis.manager.back.repository.LaunchConfigRepository;
import org.weasis.manager.back.repository.LaunchPreferredRepository;
import org.weasis.manager.back.repository.LaunchRepository;
import org.weasis.manager.back.repository.LaunchRepositoryTest;
import org.weasis.manager.back.repository.TargetRepository;
import org.weasis.manager.back.service.GroupService;
import org.weasis.manager.back.service.LaunchPreferenceService;

@ExtendWith(MockitoExtension.class)
class LaunchPreferenceServiceImplTest {

	// Init mocks
	private final LaunchRepository launchRepositoryMock = Mockito.mock(LaunchRepository.class);

	private final LaunchConfigRepository launchConfigRepositoryMock = Mockito.mock(LaunchConfigRepository.class);

	private final LaunchPreferredRepository launchPreferedRepositoryMock = Mockito
			.mock(LaunchPreferredRepository.class);

	private final TargetRepository targetRepositoryMock = Mockito.mock(TargetRepository.class);

	private final GroupService groupServiceMock = Mockito.mock(GroupService.class);

	private LaunchPreferenceService launchPreferenceService;

	@BeforeEach
	public void setUp() {
		// Build entity for mocks
		// LaunchConfigEntity
		LaunchConfigEntity launchConfigEntity = new LaunchConfigEntity();
		launchConfigEntity.setId(1L);
		launchConfigEntity.setName("LaunchConfigName");
		// TargetEntity
		TargetEntity targetEntity = new TargetEntity();
		targetEntity.setName("TargetName");
		targetEntity.setType(TargetType.USER);
		targetEntity.setId(1L);
		// LaunchPreferedEntity
		LaunchPreferredEntity launchPreferedEntity = new LaunchPreferredEntity();
		launchPreferedEntity.setId(1L);
		launchPreferedEntity.setName("launch");
		launchPreferedEntity.setType(PreferredType.EXT_CFG.getCode());
		// GroupEntity
		GroupEntity groupEntity = new GroupEntity();
		GroupEntityPK groupEntityPK = new GroupEntityPK();
		groupEntityPK.setGroupId(1L);
		groupEntityPK.setMemberId(1L);
		groupEntity.setGroupEntityPK(groupEntityPK);

		// Define the behaviour of the mocks

		// TargetRepository
		Mockito.when(targetRepositoryMock.findByNameIgnoreCase(Mockito.anyString())).thenReturn(targetEntity);
		Mockito.when(
				targetRepositoryMock.findByNameIgnoreCaseAndType(Mockito.anyString(), Mockito.any(TargetType.class)))
				.thenReturn(targetEntity);
		Mockito.when(targetRepositoryMock.existsByNameIgnoreCase(Mockito.anyString())).thenReturn(false);
		Mockito.when(targetRepositoryMock.save(Mockito.any(TargetEntity.class))).thenReturn(targetEntity);
		Mockito.when(targetRepositoryMock.findById(Mockito.anyLong())).thenReturn(Optional.of(targetEntity));

		// LaunchConfigRepository
		Mockito.when(launchConfigRepositoryMock.findByName(Mockito.anyString())).thenReturn(launchConfigEntity);
		Mockito.when(launchConfigRepositoryMock.findAll()).thenReturn(Collections.singletonList(launchConfigEntity));
		Mockito.when(launchConfigRepositoryMock.findById(Mockito.anyLong()))
				.thenReturn(Optional.of(launchConfigEntity));
		Mockito.when(launchConfigRepositoryMock.saveAll(Mockito.anyCollection()))
				.thenReturn(Collections.singletonList(launchConfigEntity));

		// LaunchPreferedRepository
		Mockito.when(launchPreferedRepositoryMock.findByName(Mockito.anyString())).thenReturn(launchPreferedEntity);
		Mockito.when(launchPreferedRepositoryMock.findAll())
				.thenReturn(Collections.singletonList(launchPreferedEntity));
		Mockito.when(launchPreferedRepositoryMock.findById(Mockito.anyLong()))
				.thenReturn(Optional.of(launchPreferedEntity));
		Mockito.when(launchPreferedRepositoryMock.findByType(Mockito.anyString()))
				.thenReturn(Collections.singletonList(launchPreferedEntity));

		// Group Service
		Mockito.when(groupServiceMock.retrieveGroupsByMember(Mockito.any(TargetEntity.class)))
				.thenReturn(Collections.singletonList(groupEntity));

		// LaunchRepository
		LaunchEntity launchEntity = new LaunchEntity();
		launchEntity.setSelection("weasis");
		LaunchEntityPK launchEntityPK = new LaunchEntityPK();
		launchEntityPK.setLaunchConfigId(1L);
		launchEntityPK.setLaunchPreferredId(1L);
		launchEntityPK.setTargetId(1L);
		launchEntity.setLaunchEntityPK(launchEntityPK);
		Optional<LaunchEntity> oLaunchEntity = Optional.of(launchEntity);
		Mockito.when(launchRepositoryMock.findOne(Mockito.any(Specification.class))).thenReturn(oLaunchEntity);
		Mockito.when(launchRepositoryMock.save(Mockito.any())).thenReturn(null);
		Mockito.when(launchRepositoryMock.findAll(Mockito.any(Specification.class)))
				.thenReturn(new ArrayList(Arrays.asList(launchEntity)));
		Mockito.doNothing().when(launchRepositoryMock).deleteAll(Mockito.any());

		// Build the mocked launch preference service
		launchPreferenceService = new LaunchPreferenceServiceImpl(launchRepositoryMock, launchConfigRepositoryMock,
				launchPreferedRepositoryMock, targetRepositoryMock, groupServiceMock);
	}

	/**
	 * Should retrieve the launch value requested Initial: call the mocked service to
	 * retrieve the data
	 * <p>
	 * Expected: retrieve the mocked value "Value"
	 */
	@Test
	void shouldRetrieveLaunchValueRequested() {
		// Call service
		String valueToTest = launchPreferenceService.retrieveLaunchValue("TargetName", "ConfigName", "PreferedName",
				false);

		// Test result
		assertEquals("weasis", valueToTest);
	}

	/**
	 * Should retrieve all weasis config Initial: call the mocked service to retrieve the
	 * WeasisConfig data
	 * <p>
	 * Expected: retrieve the mocked value and findAll has been called once
	 */
	@Test
	void shouldRetrieveAllWeasisConfig() {
		// Call service
		List<WeasisConfig> weasisConfigs = launchPreferenceService.getAllWeasisConfig();

		// Test results
		assertEquals(1, weasisConfigs.size());
		assertEquals(Long.valueOf(1), weasisConfigs.get(0).getId());
		assertEquals("LaunchConfigName", weasisConfigs.get(0).getName());
		Mockito.verify(launchConfigRepositoryMock, Mockito.times(1)).findAll();
	}

	/**
	 * Should call save method to create a new launch
	 */
	@Test
	void shouldCreateLaunchPreferenceTest() {
		// Init data
		TargetEntity targetEntity = new TargetEntity();
		targetEntity.setName("TargetName");
		targetEntity.setType(TargetType.USER);
		WeasisConfig weasisConfig = new WeasisConfig();
		weasisConfig.setId(1L);
		weasisConfig.setName("LaunchConfigName");
		LaunchPreference launchPreference = new LaunchPreference(1L, "LaunchPreferedEntity", "PreferenceValue");

		// Call service
		launchPreferenceService.createLaunchPreference(targetEntity, weasisConfig, launchPreference);

		// Test results
		Mockito.verify(launchRepositoryMock, Mockito.times(1)).save(Mockito.any());
	}

	/**
	 * Should call findByName method from launchPreferedRepository and retrieve the
	 * correct id
	 * <p>
	 * Expected: id found: 1
	 */
	@Test
	void shouldGetLaunchPreferedIdTest() {

		// Call service
		Long launchPreferedId = launchPreferenceService.getLaunchPreferedId("LaunchPreferedName");

		// Test results
		Mockito.verify(launchPreferedRepositoryMock, Mockito.times(1)).findByName(Mockito.any());
		assertEquals(Long.valueOf(1), launchPreferedId);
	}

	/**
	 * Test method getLaunchPreferences
	 * <p>
	 * Expected: - the different call to the repositories are made - the value "weasis"
	 * has been retrieve in the launch preference value
	 */
	@Test
	void shouldGetLaunchPreferencesTest() throws SQLException {
		// Init data
		TargetEntity targetEntity = new TargetEntity();
		targetEntity.setName("User");
		WeasisConfig weasisConfig = new WeasisConfig(1L, "WeasisConfig");

		// Call service
		LaunchPreferencesData launchPreferences = launchPreferenceService.getLaunchPreferences(targetEntity,
				weasisConfig);

		// Test results
		Mockito.verify(launchPreferedRepositoryMock, Mockito.times(1)).findAll();
		Mockito.verify(targetRepositoryMock, Mockito.times(1)).findByNameIgnoreCase(Mockito.anyString());
		Mockito.verify(launchConfigRepositoryMock, Mockito.times(1)).findById(Mockito.anyLong());
		Mockito.verify(launchRepositoryMock, Mockito.times(1)).findAll(Mockito.any(Specification.class));
		Mockito.verify(launchPreferedRepositoryMock, Mockito.times(1)).findById(Mockito.anyLong());
		assertEquals("weasis", launchPreferences.getPreferenceLaunch().getValue());
	}

	/**
	 * Test method updateLaunchPreference
	 * <p>
	 * Expected: - save has been called to update the launch repository
	 */
	@Test
	void shouldUpdateLaunchPreferenceTest() throws SQLException {

		// Init data
		TargetEntity targetEntity = new TargetEntity();
		targetEntity.setName("User");
		WeasisConfig weasisConfig = new WeasisConfig(1L, "WeasisConfig");
		LaunchPreference launchPreference = new LaunchPreference(1L, "launch", "weasis");

		// Call service
		launchPreferenceService.updateLaunchPreference(targetEntity, weasisConfig, launchPreference);

		// Test results
		Mockito.verify(launchRepositoryMock, Mockito.times(1)).save(Mockito.any());
	}

	/**
	 * Test method deleteLaunchPreference
	 * <p>
	 * Expected: - delete has been called to delete the selected launch entity
	 */
	@Test
	void shouldDeleteLaunchPreference() throws SQLException {
		// Init data
		TargetEntity targetEntity = new TargetEntity();
		targetEntity.setName("User");
		WeasisConfig weasisConfig = new WeasisConfig(1L, "WeasisConfig");
		LaunchPreference launchPreference = new LaunchPreference(1L, "launch", "weasis");

		// Call service
		launchPreferenceService.deleteLaunchPreference(targetEntity, weasisConfig, 1L);

		// Test results
		Mockito.verify(launchRepositoryMock, Mockito.times(1)).delete(Mockito.any());
	}

	/**
	 * Test method retrieveLaunchesByHostUserConfigOrderByTargets
	 * <p>
	 * Expected: - Retrieve the launch entity mocked
	 */
	@Test
	void shouldRetrieveLaunchesByHostUserConfigOrderByTargets() {
		// Call service
		List<LaunchEntity> launchEntities = launchPreferenceService
				.retrieveLaunchesByHostUserConfigPreferedTypeOrderByTargets("pc-13850", "jdcs", "default", null);

		// Test results
		assertEquals(1, launchEntities.size());
		assertEquals(Long.valueOf(1), launchEntities.get(0).getLaunchEntityPK().getLaunchPreferredId());
		assertEquals(Long.valueOf(1), launchEntities.get(0).getLaunchEntityPK().getLaunchConfigId());
		assertEquals(Long.valueOf(1), launchEntities.get(0).getLaunchEntityPK().getTargetId());
		assertEquals("LaunchConfigName", launchEntities.get(0).getAssociatedConfig().getName());
		assertEquals("launch", launchEntities.get(0).getAssociatedPreferred().getName());
		assertEquals("TARGETNAME", launchEntities.get(0).getAssociatedTarget().getName());
	}

	/**
	 * Test method buildLaunchConfiguration
	 * <p>
	 * Expected: retrieve mocked values - key: PreferedType.EXT_CFG - value: weasis
	 */
	@Test
	void shouldBuildLaunchConfiguration() {
		// Init data
		MultiValueMap<String, String> launchPropertiesMap = new LinkedMultiValueMap<>();

		// Call service
		MultiValueMap<String, String> map = launchPreferenceService.buildLaunchConfiguration(launchPropertiesMap,
				"user", "host", "config");

		// Test results
		assertEquals(1, map.size());
		assertEquals("weasis", map.get(PreferredType.EXT_CFG.getCode()).get(0));
	}

	/**
	 * Test method distinctByKey
	 * <p>
	 * Initial: List<LaunchEntity>: - LaunchEntity -> Prefered Name=xxx Value=1 -
	 * LaunchEntity -> Prefered Name=XXX Value=2 - LaunchEntity -> Prefered Name=yyy
	 * Value=3
	 * <p>
	 * Expected: List<LaunchEntity>: - LaunchEntity -> Prefered Name=xxx Value=1 -
	 * LaunchEntity -> Prefered Name=yyy Value=3
	 */
	@Test
	void shouldDistinctByKey() {
		// Init data
		List<LaunchEntity> launches = new LinkedList<>();

		// Create Launches
		LaunchEntity launchUser = LaunchRepositoryTest.buildLaunchEntity(1L, "TargetName", TargetType.USER, 1L,
				"LaunchConfigName", 1L, "xxx", PreferredType.EXT_CFG, "1");
		LaunchEntity launchHost = LaunchRepositoryTest.buildLaunchEntity(1L, "TargetName", TargetType.HOST, 1L,
				"LaunchConfigName", 1L, "XXX", PreferredType.EXT_CFG, "2");
		LaunchEntity launchHostGroup = LaunchRepositoryTest.buildLaunchEntity(1L, "TargetName", TargetType.HOST_GROUP,
				1L, "LaunchConfigName", 1L, "yyy", PreferredType.EXT_CFG, "3");

		// Add in the list
		launches.add(launchUser);
		launches.add(launchHost);
		launches.add(launchHostGroup);

		// Test initial
		assertEquals(3, launches.size());
		assertEquals("xxx", launches.get(0).getAssociatedPreferred().getName());
		assertEquals("XXX", launches.get(1).getAssociatedPreferred().getName());
		assertEquals("yyy", launches.get(2).getAssociatedPreferred().getName());

		// Call filter
		List<LaunchEntity> toTest = launches.stream()
				.filter(launchPreferenceService.distinctByKey(l -> l.getAssociatedPreferred().getName().toLowerCase()))
				.collect(Collectors.toList());

		// Test filter
		assertEquals(2, toTest.size());
		assertEquals("xxx", toTest.get(0).getAssociatedPreferred().getName());
		assertEquals("yyy", toTest.get(1).getAssociatedPreferred().getName());
	}

	/**
	 * Test method freeMarkerModelMapping
	 * <p>
	 * Initial: LaunchPropertiesMap: Key: Property Values {aaa+bbb}, {ccc ddd} Key:
	 * Argument Values {eee+fff}, {ggg hhh} Key: other Values {iii}, {jjj}
	 * <p>
	 * <p>
	 * Expected: Attributes have been added Key: Property Values {aaa bbb}, {ccc ddd} Key:
	 * Argument Values {eee fff}, {ggg hhh} Key: other Values {iii}
	 */
	@Test
	void shouldAddValuesInFreemarkerModel() {
		// Init data
		Model model = new ExtendedModelMap();
		MultiValueMap<String, String> launchPropertiesMap = new LinkedMultiValueMap<>();
		launchPropertiesMap.add(PreferredType.PROPERTY.getCode(), "aaa+bbb");
		launchPropertiesMap.add(PreferredType.PROPERTY.getCode(), "ccc ddd");
		launchPropertiesMap.add(PreferredType.ARGUMENT.getCode(), "eee+fff");
		launchPropertiesMap.add(PreferredType.ARGUMENT.getCode(), "ggg hhh");
		launchPropertiesMap.add(PreferredType.EXT_CFG.getCode(), "iii");
		launchPropertiesMap.add(PreferredType.EXT_CFG.getCode(), "jjj");

		// Call service
		launchPreferenceService.freeMarkerModelMapping(model, launchPropertiesMap);

		// Test model
		assertTrue(model.containsAttribute(PreferredType.PROPERTY.getCode()));
		assertTrue(model.containsAttribute(PreferredType.ARGUMENT.getCode()));
		assertTrue(model.containsAttribute(PreferredType.EXT_CFG.getCode()));
		assertEquals("aaa bbb",
				((Object[]) Objects.requireNonNull(model.getAttribute(PreferredType.PROPERTY.getCode())))[0]);
		assertEquals("ccc ddd",
				((Object[]) Objects.requireNonNull(model.getAttribute(PreferredType.PROPERTY.getCode())))[1]);
		assertEquals("eee fff",
				((Object[]) Objects.requireNonNull(model.getAttribute(PreferredType.ARGUMENT.getCode())))[0]);
		assertEquals("ggg hhh",
				((Object[]) Objects.requireNonNull(model.getAttribute(PreferredType.ARGUMENT.getCode())))[1]);
		assertEquals("iii", model.getAttribute(PreferredType.EXT_CFG.getCode()));
	}

	/**
	 * Test the method checkOnEmptyValues
	 * <p>
	 * Check if values found in DB should be kept in the freemarker mapping: Used to avoid
	 * for example: value= "http://weasis-dev.hcuge.ch/weasis-" instead of value=
	 * "http://weasis-dev.hcuge.ch/weasis"
	 * <p>
	 * Test: LaunchEntity Property Empty Values Expected: should return true Test:
	 * LaunchEntity Property No Empty Values Expected: should return true Test:
	 * LaunchEntity Other Empty Values Expected: should return false Test: LaunchEntity
	 * Other No Empty Values Expected: should return true
	 */
	@Test
	void checkOnEmptyValuesTest() {
		// Test: LaunchEntity Property Empty Values Expected: should return true
		LaunchEntity launchEntity = LaunchRepositoryTest.buildLaunchEntity(1L, "TargetName", TargetType.USER, 1L,
				"LaunchConfigName", 1L, "ext-config", PreferredType.PROPERTY, " ");
		assertTrue(launchPreferenceService.checkOnEmptyValues(launchEntity));

		// Test: LaunchEntity Property No Empty Values Expected: should return true
		launchEntity.setSelection("Test");
		assertTrue(launchPreferenceService.checkOnEmptyValues(launchEntity));

		// Test: LaunchEntity Other Empty Values Expected: should return false
		launchEntity.setSelection(" ");
		launchEntity.getAssociatedPreferred().setType(PreferredType.EXT_CFG.getCode());
		assertFalse(launchPreferenceService.checkOnEmptyValues(launchEntity));

		// Test: LaunchEntity Other No Empty Values Expected: should return true
		launchEntity.setSelection("Test");
		assertTrue(launchPreferenceService.checkOnEmptyValues(launchEntity));
	}

	/**
	 * Test method createLaunchConfigs
	 * <p>
	 * Expected: saveAll on repository has been called
	 */
	@Test
	void createLaunchConfigsTest() {

		// Init data
		LaunchConfigEntity launchConfigEntity = new LaunchConfigEntity();
		launchConfigEntity.setId(1L);
		launchConfigEntity.setName("LaunchConfigName");

		// Call service
		launchPreferenceService.createLaunchConfigs(Collections.singletonList(launchConfigEntity));

		// Test results
		Mockito.verify(launchConfigRepositoryMock, Mockito.times(1)).saveAll(Mockito.any());
	}

	/**
	 * Test method createLaunchPrefered
	 * <p>
	 * Expected: saveAll on repository has been called
	 */
	@Test
	void createLaunchPreferedTest() {
		// Init data
		LaunchPreferredEntity launchPreferedEntity = new LaunchPreferredEntity();
		launchPreferedEntity.setId(1L);
		launchPreferedEntity.setName("LaunchConfigName");
		launchPreferedEntity.setType("Type");

		// Call service
		launchPreferenceService.createLaunchPrefered(Collections.singletonList(launchPreferedEntity));

		// Test results
		Mockito.verify(launchPreferedRepositoryMock, Mockito.times(1)).saveAll(Mockito.any());
	}

	/**
	 * Test method checkParametersCreateLaunches
	 * <p>
	 * - Case there is an error in the request body or empty lists Expected: Bad request +
	 * ErrorMessage in the body with correct value
	 */
	// TODO: to modify and set back
	// @Test
	// void checkParametersCreateLaunchesCaseWrongParametersTest() {
	// // Init data
	// List<LaunchEntity> launches = new ArrayList<>();
	//
	// // Call service
	// ResponseEntity<Object> responseEntity =
	// launchPreferenceService.checkParametersLaunches(launches, "created");
	//
	// // Test results
	// assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
	// assertEquals(new ErrorMessage("Launches not created: wrong parameters"),
	// responseEntity.getBody());
	// }

	/**
	 * Test method checkParametersCreateLaunches
	 * <p>
	 * - Case config name does not exist in database Expected: Bad request + ErrorMessage
	 * in the body with correct value
	 */
	// TODO: to modify and set back
	// @Test
	// void checkParametersCreateLaunchesCaseConfigNameDoesNotExistTest() {
	// // Init data
	// List<LaunchEntity> launches = new ArrayList<>();
	// LaunchEntity launchUser = LaunchRepositoryTest.buildLaunchEntity(1L, "TargetName",
	// TargetType.USER, 1L,
	// "LaunchConfigName", 1L, "ext-config", PreferredType.EXT_CFG, "alternatecdb");
	// launches.add(launchUser);
	// Instant tStart = Instant.now();
	//
	// // Mock repository
	// Mockito.when(launchConfigRepositoryMock.existsByName(Mockito.anyString())).thenReturn(false);
	//
	// // Call service
	// ResponseEntity<Object> responseEntity =
	// launchPreferenceService.checkParametersLaunches(launches, tStart,
	// "created");
	//
	// // Test results
	// assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
	// assertEquals(new ErrorMessage("Launches not created: one of the config does not
	// exist"),
	// responseEntity.getBody());
	// }

	/**
	 * Test method checkParametersCreateLaunches
	 * <p>
	 * - Case prefered name does not exist in database Expected: Bad request +
	 * ErrorMessage in the body with correct value
	 */
	// TODO: to modify and set back
	// @Test
	// void checkParametersCreateLaunchesCasePreferedNameDoesNotExistTest() {
	// // Init data
	// List<LaunchEntity> launches = new ArrayList<>();
	// LaunchEntity launchUser = LaunchRepositoryTest.buildLaunchEntity(1L, "TargetName",
	// TargetType.USER, 1L,
	// "LaunchConfigName", 1L, "ext-config", PreferredType.EXT_CFG, "alternatecdb");
	// launches.add(launchUser);
	// Instant tStart = Instant.now();
	//
	// // Mock repository
	// Mockito.when(launchConfigRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
	// Mockito.when(launchPreferedRepositoryMock.existsByName(Mockito.anyString())).thenReturn(false);
	//
	// // Call service
	// ResponseEntity<Object> responseEntity =
	// launchPreferenceService.checkParametersLaunches(launches, tStart,
	// "created");
	//
	// // Test results
	// assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
	// assertEquals(new ErrorMessage("Launches not created: one of the prefered does not
	// exist"),
	// responseEntity.getBody());
	// }

	/**
	 * Test method checkParametersCreateLaunches
	 * <p>
	 * - Case target name does not exist in database Expected: Bad request + ErrorMessage
	 * in the body with correct value
	 */
	// TODO: to modify and set back
	// @Test
	// void checkParametersCreateLaunchesCaseTargetNameDoesNotExistTest() {
	// // Init data
	// List<LaunchEntity> launches = new ArrayList<>();
	// LaunchEntity launchUser = LaunchRepositoryTest.buildLaunchEntity(1L, "TargetName",
	// TargetType.USER, 1L,
	// "LaunchConfigName", 1L, "ext-config", PreferredType.EXT_CFG, "alternatecdb");
	// launches.add(launchUser);
	// Instant tStart = Instant.now();
	//
	// // Mock repository
	// Mockito.when(launchConfigRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
	// Mockito.when(launchPreferedRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
	// Mockito.when(targetRepositoryMock.existsByNameIgnoreCase(Mockito.anyString())).thenReturn(false);
	//
	// // Call service
	// ResponseEntity<Object> responseEntity =
	// launchPreferenceService.checkParametersLaunches(launches, tStart,
	// "created");
	//
	// // Test results
	// assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
	// assertEquals(new ErrorMessage("Launches not created: one of the target does not
	// exist"),
	// responseEntity.getBody());
	// }

	/**
	 * Test method checkParametersCreateLaunches
	 * <p>
	 * - Case no errors Expected: return null
	 */
	// TODO: to modify and set back
	// @Test
	// void checkParametersCreateLaunchesCaseNoErrorTest() {
	// // Init data
	// List<LaunchEntity> launches = new ArrayList<>();
	// LaunchEntity launchUser = LaunchRepositoryTest.buildLaunchEntity(1L, "TargetName",
	// TargetType.USER, 1L,
	// "LaunchConfigName", 1L, "ext-config", PreferredType.EXT_CFG, "alternatecdb");
	// launches.add(launchUser);
	// Instant tStart = Instant.now();
	//
	// // Mock repository
	// Mockito.when(launchConfigRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
	// Mockito.when(launchPreferedRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
	// Mockito.when(targetRepositoryMock.existsByNameIgnoreCase(Mockito.anyString())).thenReturn(true);
	//
	// // Call service
	// ResponseEntity<Object> responseEntity =
	// launchPreferenceService.checkParametersLaunches(launches, tStart,
	// "created");
	//
	// // Test results
	// assertNull(responseEntity);
	// }

	/**
	 * Test method createLaunches
	 * <p>
	 * Expected: - saveAll has been called - entities are returned with correct values
	 */
	@Test
	void createLaunchesTest() {

		// Mock repositories
		LaunchEntity launch = LaunchRepositoryTest.buildLaunchEntity(1L, "TargetName", TargetType.USER, 1L,
				"LaunchConfigName", 1L, "LaunchPreferedName", PreferredType.EXT_CFG, "launchValue");
		LaunchPreferredEntity launchPreferedEntity = launch.getAssociatedPreferred();
		LaunchConfigEntity launchConfigEntity = launch.getAssociatedConfig();
		TargetEntity targetEntity = launch.getAssociatedTarget();
		Mockito.when(launchPreferedRepositoryMock.findByNameIn(Mockito.anyList()))
				.thenReturn(Collections.singletonList(launchPreferedEntity));
		Mockito.when(launchConfigRepositoryMock.findByNameIn(Mockito.anyList()))
				.thenReturn(Collections.singletonList(launchConfigEntity));
		Mockito.when(targetRepositoryMock.findByNameIn(Mockito.anyList()))
				.thenReturn(Collections.singletonList(targetEntity));
		Mockito.when(launchRepositoryMock.saveAll(Mockito.any())).thenReturn(new ArrayList(List.of(launch)));

		// Call service
		List<LaunchEntity> launchesToTest = new ArrayList<>();
		LaunchEntity launchEntityToTest = new LaunchEntity();
		launchesToTest.add(launchEntityToTest);
		launchEntityToTest.setSelection("launchValue");
		LaunchPreferredEntity launchPreferedEntityToTest = new LaunchPreferredEntity();
		launchPreferedEntityToTest.setName("LaunchPreferedName");
		LaunchConfigEntity launchConfigEntityToTest = new LaunchConfigEntity();
		launchConfigEntityToTest.setName("LaunchConfigName");
		TargetEntity targetEntityToTest = new TargetEntity();
		targetEntityToTest.setName("TargetName");
		launchEntityToTest.setAssociatedConfig(launchConfigEntityToTest);
		launchEntityToTest.setAssociatedPreferred(launchPreferedEntityToTest);
		launchEntityToTest.setAssociatedTarget(targetEntityToTest);

		List<LaunchEntity> launches = launchPreferenceService.createLaunches(launchesToTest);

		// Test result
		Mockito.verify(launchRepositoryMock, Mockito.times(1)).saveAll(Mockito.any());
		assertEquals(1, launches.size());
		assertEquals(Long.valueOf(1), launches.get(0).getLaunchEntityPK().getLaunchConfigId());
		assertEquals(Long.valueOf(1), launches.get(0).getLaunchEntityPK().getLaunchPreferredId());
		assertEquals(Long.valueOf(1), launches.get(0).getLaunchEntityPK().getTargetId());
		assertEquals("LaunchPreferedName", launches.get(0).getAssociatedPreferred().getName());
		assertEquals("LaunchConfigName", launches.get(0).getAssociatedConfig().getName());
		assertEquals("TARGETNAME", launches.get(0).getAssociatedTarget().getName());
		assertEquals("launchValue", launches.get(0).getSelection());
	}

	/**
	 * Test method checkParametersDeleteLaunches: Case no error
	 * <p>
	 * Expected: return null
	 */
	// TODO: to modify and set back
	// @Test
	// void checkParametersDeleteLaunchesCaseNoErrorTest() {
	//
	// // Init data
	// List<LaunchEntity> launches = new ArrayList<>();
	// LaunchEntity launchUser = LaunchRepositoryTest.buildLaunchEntity(1L, "TargetName",
	// TargetType.USER, 1L,
	// "LaunchConfigName", 1L, "PreferedName", PreferredType.EXT_CFG, "LaunchValue");
	// launches.add(launchUser);
	// Instant tStart = Instant.now();
	//
	// // Mock repository
	// Mockito.when(launchConfigRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
	// Mockito.when(launchPreferedRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
	// Mockito.when(targetRepositoryMock.existsByNameIgnoreCase(Mockito.anyString())).thenReturn(true);
	// Mockito.when(launchRepositoryMock.existsById(Mockito.any())).thenReturn(true);
	//
	// // call service
	// ResponseEntity<Object> result =
	// launchPreferenceService.checkParametersDeleteLaunches(launches, tStart);
	//
	// // Test result
	// assertNull(result);
	// }

	/**
	 * Test method checkParametersDeleteLaunches: Case some launch doesn't exist
	 * <p>
	 * Expected: return not null
	 */
	// TODO: to modify and set back
	// @Test
	// void checkParametersDeleteLaunchesCaseSomeLaunchesDoesNotExistTest() {
	//
	// // Init data
	// List<LaunchEntity> launches = new ArrayList<>();
	// LaunchEntity launchUser = LaunchRepositoryTest.buildLaunchEntity(1L, "TargetName",
	// TargetType.USER, 1L,
	// "LaunchConfigName", 1L, "PreferedName", PreferredType.EXT_CFG, "LaunchValue");
	// launches.add(launchUser);
	// Instant tStart = Instant.now();
	//
	// // Mock repository
	// Mockito.when(launchConfigRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
	// Mockito.when(launchPreferedRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
	// Mockito.when(targetRepositoryMock.existsByNameIgnoreCase(Mockito.anyString())).thenReturn(true);
	// Mockito.when(launchRepositoryMock.existsById(Mockito.any())).thenReturn(false);
	//
	// // call service
	// ResponseEntity<Object> result =
	// launchPreferenceService.checkParametersDeleteLaunches(launches, tStart);
	//
	// // Test result
	// assertNotNull(result);
	// }

	/**
	 * Test method deleteLaunches
	 * <p>
	 * Expected: deleteAll has been called
	 */
	@Test
	void deleteLaunchesTest() {

		// Init data
		List<LaunchEntity> launches = new ArrayList<>();
		LaunchEntity launchUser = LaunchRepositoryTest.buildLaunchEntity(1L, "TargetName", TargetType.USER, 1L,
				"LaunchConfigName", 1L, "PreferedName", PreferredType.EXT_CFG, "LaunchValue");
		launches.add(launchUser);

		// call service
		launchPreferenceService.deleteLaunches(launches);

		// Test result
		Mockito.verify(launchRepositoryMock, Mockito.times(1)).deleteAll(Mockito.any());
	}

	/**
	 * Test method hasLaunchWithTargetName:Case launch exist
	 * <p>
	 * Expected: return true
	 */
	@Test
	void hasLaunchWithTargetNameCaseLaunchFoundTest() {

		// Mock data
		Mockito.when(launchRepositoryMock.existsByLaunchEntityPKTargetId(Mockito.anyLong())).thenReturn(true);

		// call service and test result
		assertTrue(launchPreferenceService.hasLaunchWithTargetName("targetName"));
	}

	/**
	 * Test method hasLaunchWithTargetName:Case launch does not exist
	 * <p>
	 * Expected: return false
	 */
	@Test
	void hasLaunchWithTargetNameCaseLaunchNotFoundTest() {

		// Mock data
		Mockito.when(launchRepositoryMock.existsByLaunchEntityPKTargetId(Mockito.anyLong())).thenReturn(false);

		// call service and test result
		assertFalse(launchPreferenceService.hasLaunchWithTargetName("targetName"));
	}

	/**
	 * Test method checkParameterDeleteLaunchConfig: case wrong parameters
	 * <p>
	 * Expected: - Bad request - Error message
	 */
	@Test
	void checkParameterDeleteLaunchConfigCaseWrongParametersTest() {
		// Init data
		Instant tStart = Instant.now();

		// Call service
		ResponseEntity<Object> responseEntity = launchPreferenceService.checkParameterDeleteLaunchConfig("", tStart);

		// Test results
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals(new ErrorMessage("Delete not done: wrong parameters"), responseEntity.getBody());
	}

	/**
	 * Test method checkParameterDeleteLaunchConfig: case launch config not existing
	 * <p>
	 * Expected: - Bad request - Error message
	 */
	@Test
	void checkParameterDeleteLaunchConfigCaseLaunchConfigNotExistingTest() {
		// Init data
		Instant tStart = Instant.now();

		// Mock data
		Mockito.when(launchConfigRepositoryMock.existsByName(Mockito.anyString())).thenReturn(false);

		// Call service
		ResponseEntity<Object> responseEntity = launchPreferenceService
				.checkParameterDeleteLaunchConfig("launchConfigName", tStart);

		// Test results
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals(new ErrorMessage("Delete not done: launch config not existing"), responseEntity.getBody());
	}

	/**
	 * Test method checkParameterDeleteLaunchConfig: case a launch is associated to a
	 * launch config
	 * <p>
	 * Expected: - Bad request - Error message
	 */
	@Test
	void checkParameterDeleteLaunchConfigCaseLaunchAssociatedTest() {
		// Init data
		Instant tStart = Instant.now();

		// Mock data
		Mockito.when(launchConfigRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
		Mockito.when(launchRepositoryMock.existsByLaunchEntityPKLaunchConfigId(Mockito.anyLong())).thenReturn(true);
		// Call service
		ResponseEntity<Object> responseEntity = launchPreferenceService
				.checkParameterDeleteLaunchConfig("launchConfigName", tStart);

		// Test results
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals(new ErrorMessage(
				"Delete not done: a launch is associated to the launch config. Please remove launch before deleting launch config."),
				responseEntity.getBody());
	}

	/**
	 * Test method checkParameterDeleteLaunchConfig: case no error
	 * <p>
	 * Expected: - return null
	 */
	@Test
	void checkParameterDeleteLaunchConfigCaseNoErrorTest() {
		// Init data
		Instant tStart = Instant.now();

		// Mock data
		Mockito.when(launchConfigRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
		Mockito.when(launchRepositoryMock.existsByLaunchEntityPKLaunchConfigId(Mockito.anyLong())).thenReturn(false);
		// Call service
		ResponseEntity<Object> responseEntity = launchPreferenceService
				.checkParameterDeleteLaunchConfig("launchConfigName", tStart);

		// Test results
		assertNull(responseEntity);
	}

	/**
	 * Test method deleteLaunchConfig
	 * <p>
	 * Expected: Delete has been called
	 */
	@Test
	void deleteLaunchConfigTest() {

		// call service
		launchPreferenceService.deleteLaunchConfig("launchConfigName");

		// Test result
		Mockito.verify(launchConfigRepositoryMock, Mockito.times(1)).delete(Mockito.any());
	}

	/**
	 * Test method checkParameterDeleteLaunchPrefered: case wrong parameters
	 * <p>
	 * Expected: - Bad request - Error message
	 */
	@Test
	void checkParameterDeleteLaunchPreferedCaseWrongParametersTest() {
		// Init data
		Instant tStart = Instant.now();

		// Call service
		ResponseEntity<Object> responseEntity = launchPreferenceService.checkParameterDeleteLaunchPrefered("", tStart);

		// Test results
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals(new ErrorMessage("Delete not done: wrong parameters"), responseEntity.getBody());
	}

	/**
	 * Test method checkParameterDeleteLaunchPrefered: case launch prefered not existing
	 * <p>
	 * Expected: - Bad request - Error message
	 */
	@Test
	void checkParameterDeleteLaunchPreferedCaseLaunchPreferedNotExistingTest() {
		// Init data
		Instant tStart = Instant.now();

		// Mock data
		Mockito.when(launchPreferedRepositoryMock.existsByName(Mockito.anyString())).thenReturn(false);

		// Call service
		ResponseEntity<Object> responseEntity = launchPreferenceService
				.checkParameterDeleteLaunchPrefered("launchPrefered", tStart);

		// Test results
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals(new ErrorMessage("Delete not done: launch prefered not existing"), responseEntity.getBody());
	}

	/**
	 * Test method checkParameterDeleteLaunchPrefered: case a launch is associated to a
	 * launch config
	 * <p>
	 * Expected: - Bad request - Error message
	 */
	@Test
	void checkParameterDeleteLaunchPreferedCaseLaunchAssociatedTest() {
		// Init data
		Instant tStart = Instant.now();

		// Mock data
		Mockito.when(launchPreferedRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
		Mockito.when(launchRepositoryMock.existsByLaunchEntityPKLaunchPreferredId(Mockito.anyLong())).thenReturn(true);
		// Call service
		ResponseEntity<Object> responseEntity = launchPreferenceService
				.checkParameterDeleteLaunchPrefered("launchPreferedName", tStart);

		// Test results
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals(new ErrorMessage(
				"Delete not done: a launch is associated to the launch prefered. Please remove launch before deleting launch prefered."),
				responseEntity.getBody());
	}

	/**
	 * Test method checkParameterDeleteLaunchPrefered: case no error
	 * <p>
	 * Expected: - return null
	 */
	@Test
	void checkParameterDeleteLaunchPreferedCaseNoErrorTest() {
		// Init data
		Instant tStart = Instant.now();

		// Mock data
		Mockito.when(launchPreferedRepositoryMock.existsByName(Mockito.anyString())).thenReturn(true);
		Mockito.when(launchRepositoryMock.existsByLaunchEntityPKLaunchPreferredId(Mockito.anyLong())).thenReturn(false);
		// Call service
		ResponseEntity<Object> responseEntity = launchPreferenceService
				.checkParameterDeleteLaunchPrefered("launchPreferedName", tStart);

		// Test results
		assertNull(responseEntity);
	}

	/**
	 * Test method deleteLaunchPrefered
	 * <p>
	 * Expected: Delete has been called
	 */
	@Test
	void deleteLaunchPreferedTest() {

		// call service
		launchPreferenceService.deleteLaunchPrefered("launchConfigName");

		// Test result
		Mockito.verify(launchPreferedRepositoryMock, Mockito.times(1)).delete(Mockito.any());
	}

	/**
	 * Test method retrieveGroupLaunches. Case config is null
	 * <p>
	 * Expected: - retrieve the mocked launch entities - config is null: findAll is called
	 */
	@Test
	void retrieveGroupLaunchesCaseConfigNullTest() {
		// Init data
		// Host group
		TargetEntity group = GroupRepositoryTest.buildTarget(true, 1L, "groupName", TargetType.HOST_GROUP);

		// call service
		List<LaunchEntity> launchEntities = launchPreferenceService.retrieveGroupLaunches(group, null);

		// Test result
		assertNotNull(launchEntities);
		assertEquals(1, launchEntities.size());
		Mockito.verify(launchConfigRepositoryMock, Mockito.times(1)).findAll();
		Mockito.verify(launchPreferedRepositoryMock, Mockito.times(1)).findAll();
		Mockito.verify(launchRepositoryMock, Mockito.times(1)).findAll(Mockito.any(Specification.class));
	}

	/**
	 * Test method retrieveGroupLaunches. Case config is not null
	 * <p>
	 * Expected: - retrieve the mocked launch entities - config is not null: findByName is
	 * called
	 */
	@Test
	void retrieveGroupLaunchesCaseConfigNotNullTest() {
		// Init data
		// Host group
		TargetEntity group = GroupRepositoryTest.buildTarget(true, 1L, "groupName", TargetType.HOST_GROUP);

		// call service
		List<LaunchEntity> launchEntities = launchPreferenceService.retrieveGroupLaunches(group, "launchConfigName");

		// Test result
		assertNotNull(launchEntities);
		assertEquals(1, launchEntities.size());
		Mockito.verify(launchConfigRepositoryMock, Mockito.times(1)).findByName(Mockito.anyString());
		Mockito.verify(launchPreferedRepositoryMock, Mockito.times(1)).findAll();
		Mockito.verify(launchRepositoryMock, Mockito.times(1)).findAll(Mockito.any(Specification.class));
	}

	/**
	 * Test method retrieveLaunchPrefered. Case prefered type is null
	 * <p>
	 * Expected: - retrieve the mocked launch prefered entities - prefered type is null:
	 * findAll is called
	 */
	@Test
	void retrieveLaunchPreferedCasePreferedTypeNullTest() {
		// call service
		List<LaunchPreferredEntity> launchPreferedEntities = launchPreferenceService.retrieveLaunchPrefered(null);

		// Test result
		assertNotNull(launchPreferedEntities);
		assertEquals(1, launchPreferedEntities.size());
		Mockito.verify(launchPreferedRepositoryMock, Mockito.times(1)).findAll();
	}

	/**
	 * Test method retrieveLaunchPrefered. Case prefered type is not null
	 * <p>
	 * Expected: - retrieve the mocked launch prefered entities - prefered type is not
	 * null: findByType is called
	 */
	@Test
	void retrieveLaunchPreferedCasePreferedTypeNotNullTest() {
		// call service
		List<LaunchPreferredEntity> launchPreferedEntities = launchPreferenceService
				.retrieveLaunchPrefered("preferedType");

		// Test result
		assertNotNull(launchPreferedEntities);
		assertEquals(1, launchPreferedEntities.size());
		Mockito.verify(launchPreferedRepositoryMock, Mockito.times(1)).findByType(Mockito.anyString());
	}

	/**
	 * Test method existLaunchPreferedPreferedType. Case prefered type not existing
	 * <p>
	 * Expected: - return false
	 */
	@Test
	void existLaunchPreferedPreferedTypeCaseNotExistingTest() {
		// Mock
		Mockito.when(launchPreferedRepositoryMock.existsByType(Mockito.anyString())).thenReturn(false);

		// call service
		boolean exist = launchPreferenceService.existLaunchPreferedPreferedType("preferedType");

		// Test result
		assertFalse(exist);
		Mockito.verify(launchPreferedRepositoryMock, Mockito.times(1)).existsByType(Mockito.anyString());
	}

	/**
	 * Test method existLaunchPreferedPreferedType. Case prefered type is existing
	 * <p>
	 * Expected: - return true
	 */
	@Test
	void existLaunchPreferedPreferedTypeCaseIsExistingTest() {
		// Mock
		Mockito.when(launchPreferedRepositoryMock.existsByType(Mockito.anyString())).thenReturn(true);

		// call service
		boolean exist = launchPreferenceService.existLaunchPreferedPreferedType("preferedType");

		// Test result
		assertTrue(exist);
		Mockito.verify(launchPreferedRepositoryMock, Mockito.times(1)).existsByType(Mockito.anyString());
	}

	/**
	 * Test method retrieveLaunchConfig.
	 * <p>
	 * Expected: - findAll of launchConfigRepository has been called
	 */
	@Test
	void retrieveLaunchConfigTest() {
		// call service
		List<LaunchConfigEntity> launchConfigEntities = launchPreferenceService.retrieveLaunchConfig();

		// Test result
		assertNotNull(launchConfigEntities);
		assertEquals(1, launchConfigEntities.size());
		Mockito.verify(launchConfigRepositoryMock, Mockito.times(1)).findAll();
	}

	/**
	 * Test method retrieveLaunchesById.
	 * <p>
	 * Expected: - findByLaunchEntityPKTargetId of launchRepository has been called
	 */
	@Test
	void retrieveLaunchesByIdTest() {

		TargetEntity targetEntity = new TargetEntity();
		targetEntity.setId(1L);

		// call service
		launchPreferenceService.retrieveLaunchesById(targetEntity);

		// Test result
		Mockito.verify(launchRepositoryMock, Mockito.times(1)).findByLaunchEntityPKTargetId(Mockito.anyLong());
	}

	/**
	 * Test method retrieveLaunchConfigsById.
	 * <p>
	 * Expected: - findAllById of launchConfigRepository has been called
	 */
	@Test
	void retrieveLaunchConfigsByIdTest() {
		// call service
		launchPreferenceService.retrieveLaunchConfigsById(Collections.singletonList(1L));

		// Test result
		Mockito.verify(launchConfigRepositoryMock, Mockito.times(1)).findAllById(Mockito.anyCollection());
	}

	/**
	 * Test method retrieveLaunchPreferedById.
	 * <p>
	 * Expected: - findAllById of launchPreferedRepository has been called
	 */
	@Test
	void retrieveLaunchPreferedByIdTest() {
		// call service
		launchPreferenceService.retrieveLaunchPreferedById(Collections.singletonList(1L));

		// Test result
		Mockito.verify(launchPreferedRepositoryMock, Mockito.times(1)).findAllById(Mockito.anyCollection());
	}

}
