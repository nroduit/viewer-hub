package org.weasis.manager.back.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.weasis.manager.back.config.properties.SearchCriteriaConfigurationProperties;
import org.weasis.manager.back.enums.IHERequestType;
import org.weasis.manager.back.enums.QueryLevelType;
import org.weasis.manager.back.model.WeasisIHESearchCriteria;
import org.weasis.manager.back.model.WeasisSearchCriteria;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.ConnectorQueryService;
import org.weasis.manager.back.service.ManifestService;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

class ManifestServiceImplTest {

	private final CacheService cacheServiceMock = Mockito.mock(CacheService.class);

	private final ConnectorQueryService connectorQueryService = Mockito.mock(ConnectorQueryService.class);

	private final SearchCriteriaConfigurationProperties searchCriteriaConfigurationProperties = Mockito
		.mock(SearchCriteriaConfigurationProperties.class);

	private ManifestService manifestService;

	@BeforeEach
	public void setUp() {
		manifestService = new ManifestServiceImpl(cacheServiceMock, connectorQueryService,
				searchCriteriaConfigurationProperties);
	}

	@Test
	void when_buildingManifestWithoutIHE_with_weasisSearchCriteria_should_putManifestInCache() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();

		// Call service
		manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(cacheServiceMock, Mockito.atLeastOnce()).putManifest(Mockito.anyString(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_sopInstanceUids_should_callCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setObjectUID(new LinkedHashSet<>(List.of("objectUid")));
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated()).thenReturn(Collections.emptySet());

		// Call service
		manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.atLeastOnce())
			.buildFromSopInstanceUids(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_sopInstanceUidsDeactivated_should_notCallCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setObjectUID(new LinkedHashSet<>(List.of("uid")));
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated())
			.thenReturn(Set.of(QueryLevelType.SOP_INSTANCE_UID));

		// Call service
		manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.never())
			.buildFromSopInstanceUids(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_serieInstanceUids_should_callCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setSeriesUID(new LinkedHashSet<>(List.of("uid")));
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated()).thenReturn(Collections.emptySet());

		// Call service
		manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.atLeastOnce())
			.buildFromSeriesInstanceUids(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_serieInstanceUidsDeactivated_should_notCallCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setSeriesUID(new LinkedHashSet<>(List.of("uid")));
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated())
			.thenReturn(Set.of(QueryLevelType.SERIE_INSTANCE_UID));

		// Call service
		manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.never())
			.buildFromSeriesInstanceUids(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_studyAccessionsNumber_should_callCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setAccessionNumber(new LinkedHashSet<>(List.of("uid")));
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated()).thenReturn(Collections.emptySet());

		// Call service
		manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.atLeastOnce())
			.buildFromStudyAccessionNumbers(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_studyAccessionsNumberDeactivated_should_notCallCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setAccessionNumber(new LinkedHashSet<>(List.of("uid")));
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated())
			.thenReturn(Set.of(QueryLevelType.STUDY_ACCESSION_NUMBER));

		// Call service
		manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.never())
			.buildFromStudyAccessionNumbers(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_studyUids_should_callCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setStudyUID(new LinkedHashSet<>(List.of("uid")));
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated()).thenReturn(Collections.emptySet());

		// Call service
		manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.atLeastOnce())
			.buildFromStudyInstanceUids(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_studyUidsDeactivated_should_notCallCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setStudyUID(new LinkedHashSet<>(List.of("uid")));
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated())
			.thenReturn(Set.of(QueryLevelType.STUDY_INSTANCE_UID));

		// Call service
		manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.never())
			.buildFromStudyInstanceUids(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_patientIds_should_callCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setPatientID(new LinkedHashSet<>(List.of("uid")));
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated()).thenReturn(Collections.emptySet());

		// Call service
		manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.atLeastOnce())
			.buildFromPatientIds(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_patientIdsDeactivated_should_notCallCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setPatientID(new LinkedHashSet<>(List.of("uid")));
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated())
			.thenReturn(Set.of(QueryLevelType.PATIENT_ID));

		// Call service
		manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.never())
			.buildFromPatientIds(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithIHE_with_weasisIHESearchCriteria_should_putManifestInCache() {

		// Init data
		WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();

		// Call service
		manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria, null);

		// Test results
		Mockito.verify(cacheServiceMock, Mockito.atLeastOnce()).putManifest(Mockito.anyString(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithIHE_with_iheRequestTypeStudyAndAccessionNumber_should_callCorrespondingMethod() {

		// Init data
		WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
		weasisIHESearchCriteria.setAccessionNumber(new LinkedHashSet<>(List.of("uid")));
		weasisIHESearchCriteria.setRequestType(IHERequestType.STUDY);
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated()).thenReturn(Collections.emptySet());

		// Call service
		manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.atLeastOnce())
			.buildFromStudyAccessionNumbers(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifest_with_iheRequestTypeStudyAndStudyAccessionsNumberDeactivated_should_notCallCorrespondingMethod() {

		// Init data
		WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
		weasisIHESearchCriteria.setAccessionNumber(new LinkedHashSet<>(List.of("uid")));
		weasisIHESearchCriteria.setRequestType(IHERequestType.STUDY);
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated())
			.thenReturn(Set.of(QueryLevelType.STUDY_ACCESSION_NUMBER));

		// Call service
		manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.never())
			.buildFromStudyAccessionNumbers(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithIHE_with_iheRequestTypeStudyAndStudyInstanceUids_should_callCorrespondingMethod() {

		// Init data
		WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
		weasisIHESearchCriteria.setStudyUID(new LinkedHashSet<>(List.of("uid")));
		weasisIHESearchCriteria.setRequestType(IHERequestType.STUDY);
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated()).thenReturn(Collections.emptySet());

		// Call service
		manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.atLeastOnce())
			.buildFromStudyInstanceUids(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithIHE_with_iheRequestTypeStudyAndStudyInstanceUidsDeactivated_should_callCorrespondingMethod() {

		// Init data
		WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
		weasisIHESearchCriteria.setAccessionNumber(new LinkedHashSet<>(List.of("uid")));
		weasisIHESearchCriteria.setRequestType(IHERequestType.STUDY);
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated())
			.thenReturn(Set.of(QueryLevelType.STUDY_INSTANCE_UID));

		// Call service
		manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.never())
			.buildFromStudyInstanceUids(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithIHE_with_iheRequestTypePatientAndPatientIds_should_callCorrespondingMethod() {

		// Init data
		WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
		weasisIHESearchCriteria.setPatientID("uid");
		weasisIHESearchCriteria.setRequestType(IHERequestType.PATIENT);
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated()).thenReturn(Collections.emptySet());

		// Call service
		manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.atLeastOnce())
			.buildFromPatientIds(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithIHE_with_iheRequestTypePatientAndPatientIdsDeactivated_should_callCorrespondingMethod() {

		// Init data
		WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
		weasisIHESearchCriteria.setPatientID("uid");
		weasisIHESearchCriteria.setRequestType(IHERequestType.PATIENT);
		Mockito.when(searchCriteriaConfigurationProperties.getDeactivated())
			.thenReturn(Set.of(QueryLevelType.PATIENT_ID));

		// Call service
		manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria, null);

		// Test results
		Mockito.verify(connectorQueryService, Mockito.never())
			.buildFromPatientIds(Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_retrievingManifest_should_putGetManifestFromCache() {

		// Call service
		manifestService.retrieveManifest("testWithoutIHE");

		// Test results
		Mockito.verify(cacheServiceMock, Mockito.atLeastOnce()).getManifest(Mockito.anyString());
	}

}
