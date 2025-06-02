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

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;
import org.viewer.hub.back.enums.ConnectorType;
import org.viewer.hub.back.enums.IHERequestType;
import org.viewer.hub.back.enums.WeasisManifestDicomWebLevelLimitType;
import org.viewer.hub.back.model.WeasisIHESearchCriteria;
import org.viewer.hub.back.model.WeasisSearchCriteria;
import org.viewer.hub.back.model.manifest.ArcQuery;
import org.viewer.hub.back.model.manifest.Instance;
import org.viewer.hub.back.model.manifest.Manifest;
import org.viewer.hub.back.model.manifest.Patient;
import org.viewer.hub.back.model.manifest.Serie;
import org.viewer.hub.back.model.manifest.Study;
import org.viewer.hub.back.service.CacheService;
import org.viewer.hub.back.service.ConnectorQueryService;
import org.viewer.hub.back.service.SecurityService;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ManifestServiceImplTest {

	private final CacheService cacheServiceMock = Mockito.mock(CacheService.class);

	private final ConnectorQueryService connectorQueryServiceMock = Mockito.mock(ConnectorQueryService.class);

	@Mock

	private SecurityService securityServiceMock;

	private ManifestServiceImpl manifestService;

	AutoCloseable openMocks;

	@BeforeEach
	public void setUp() {

		openMocks = MockitoAnnotations.openMocks(this);

		this.manifestService = new ManifestServiceImpl(this.cacheServiceMock, this.connectorQueryServiceMock,
				this.securityServiceMock);
	}

	@AfterEach
	void tearDown() throws Exception {
		openMocks.close();
	}

	@Test
	void when_buildingManifestWithoutIHE_with_weasisSearchCriteria_should_putManifestInCache() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();

		// Call service
		this.manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(this.cacheServiceMock, Mockito.atLeastOnce())
			.putManifestIfAbsent(Mockito.anyString(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_sopInstanceUids_should_callCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setObjectUID(new LinkedHashSet<>(List.of("objectUid")));

		// Call service
		this.manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(this.connectorQueryServiceMock, Mockito.atLeastOnce())
			.buildFromSopInstanceUids(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_serieInstanceUids_should_callCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setSeriesUID(new LinkedHashSet<>(List.of("uid")));

		// Call service
		this.manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(this.connectorQueryServiceMock, Mockito.atLeastOnce())
			.buildFromSeriesInstanceUids(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_studyAccessionsNumber_should_callCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setAccessionNumber(new LinkedHashSet<>(List.of("uid")));

		// Call service
		this.manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(this.connectorQueryServiceMock, Mockito.atLeastOnce())
			.buildFromStudyAccessionNumbers(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_studyUids_should_callCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setStudyUID(new LinkedHashSet<>(List.of("uid")));

		// Call service
		this.manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(this.connectorQueryServiceMock, Mockito.atLeastOnce())
			.buildFromStudyInstanceUids(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithoutIHE_with_patientIds_should_callCorrespondingMethod() {

		// Init data
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setPatientID(new LinkedHashSet<>(List.of("uid")));

		// Call service
		this.manifestService.buildManifest("testWithoutIHE", weasisSearchCriteria, null);

		// Test results
		Mockito.verify(this.connectorQueryServiceMock, Mockito.atLeastOnce())
			.buildFromPatientIds(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithIHE_with_weasisIHESearchCriteria_should_putManifestInCache() {

		// Init data
		WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();

		// Call service
		this.manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria, null);

		// Test results
		Mockito.verify(this.cacheServiceMock, Mockito.atLeastOnce())
			.putManifestIfAbsent(Mockito.anyString(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithIHE_with_iheRequestTypeStudyAndAccessionNumber_should_callCorrespondingMethod() {

		// Init data
		WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
		weasisIHESearchCriteria.setAccessionNumber(new LinkedHashSet<>(List.of("uid")));
		weasisIHESearchCriteria.setRequestType(IHERequestType.STUDY);

		// Call service
		this.manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria, null);

		// Test results
		Mockito.verify(this.connectorQueryServiceMock, Mockito.atLeastOnce())
			.buildFromStudyAccessionNumbers(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithIHE_with_iheRequestTypeStudyAndStudyInstanceUids_should_callCorrespondingMethod() {

		// Init data
		WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
		weasisIHESearchCriteria.setStudyUID(new LinkedHashSet<>(List.of("uid")));
		weasisIHESearchCriteria.setRequestType(IHERequestType.STUDY);

		// Call service
		this.manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria, null);

		// Test results
		Mockito.verify(this.connectorQueryServiceMock, Mockito.atLeastOnce())
			.buildFromStudyInstanceUids(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithIHE_with_iheRequestTypeStudyAndStudyInstanceUidsDeactivated_should_callCorrespondingMethod() {

		// Init data
		WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
		weasisIHESearchCriteria.setAccessionNumber(new LinkedHashSet<>(List.of("uid")));
		weasisIHESearchCriteria.setRequestType(IHERequestType.STUDY);

		// Call service
		this.manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria, null);

		// Test results
		Mockito.verify(this.connectorQueryServiceMock, Mockito.never())
			.buildFromStudyInstanceUids(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_buildingManifestWithIHE_with_iheRequestTypePatientAndPatientIds_should_callCorrespondingMethod() {

		// Init data
		WeasisIHESearchCriteria weasisIHESearchCriteria = new WeasisIHESearchCriteria();
		weasisIHESearchCriteria.setPatientID("uid");
		weasisIHESearchCriteria.setRequestType(IHERequestType.PATIENT);

		// Call service
		this.manifestService.buildManifest("testWithIHE", weasisIHESearchCriteria, null);

		// Test results
		Mockito.verify(this.connectorQueryServiceMock, Mockito.atLeastOnce())
			.buildFromPatientIds(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
	}

	@Test
	void when_retrievingManifest_should_putGetManifestFromCache() {

		// Call service
		this.manifestService.retrieveManifest("testWithoutIHE");

		// Test results
		Mockito.verify(this.cacheServiceMock, Mockito.atLeastOnce()).getManifest(Mockito.anyString());
	}

	@Test
	void when_filteringByDicomWebLevelLimitStudy_should_limitManifestAtRequestedLevel() {

		// Build manifest to test
		Manifest manifest = Manifest.builder()
			.arcQueries(List.of(ArcQuery.builder()
				.queryMode(ConnectorType.DICOM_WEB)
				.patients(Set.of(Patient.builder()
					.studies(Set.of(Study.builder().series(Set.of(Serie.builder().build())).build()))
					.build()))
				.build()))
			.build();
		ReflectionTestUtils.setField(this.manifestService, "weasisManifestDicomWebLevelLimitType",
				WeasisManifestDicomWebLevelLimitType.STUDY);

		// Call service
		this.manifestService.dicomWebLevelLimit(manifest);

		// Test results
		assertThat(manifest.getArcQueries().size()).isEqualTo(1);
		assertThat(manifest.getArcQueries().getFirst().getPatients().size()).isEqualTo(1);
		assertThat(manifest.getArcQueries().getFirst().getPatients().stream().toList().get(0).getStudies().size())
			.isEqualTo(1);
		assertThat(manifest.getArcQueries()
			.getFirst()
			.getPatients()
			.stream()
			.toList()
			.get(0)
			.getStudies()
			.stream()
			.toList()
			.get(0)
			.getSeries()
			.size()).isEqualTo(0);
	}

	@Test
	void when_filteringByDicomWebLevelLimitSerie_should_limitManifestAtRequestedLevel() {

		// Build manifest to test
		Manifest manifest = Manifest.builder()
			.arcQueries(List.of(ArcQuery.builder()
				.queryMode(ConnectorType.DICOM_WEB)
				.patients(Set.of(Patient.builder()
					.studies(Set.of(Study.builder()
						.series(Set.of(Serie.builder().instances(Set.of(Instance.builder().build())).build()))
						.build()))
					.build()))
				.build()))
			.build();
		ReflectionTestUtils.setField(this.manifestService, "weasisManifestDicomWebLevelLimitType",
				WeasisManifestDicomWebLevelLimitType.SERIE);

		// Call service
		this.manifestService.dicomWebLevelLimit(manifest);

		// Test results
		assertThat(manifest.getArcQueries().size()).isEqualTo(1);
		assertThat(manifest.getArcQueries().getFirst().getPatients().size()).isEqualTo(1);
		assertThat(manifest.getArcQueries().getFirst().getPatients().stream().toList().get(0).getStudies().size())
			.isEqualTo(1);
		assertThat(manifest.getArcQueries()
			.getFirst()
			.getPatients()
			.stream()
			.toList()
			.get(0)
			.getStudies()
			.stream()
			.toList()
			.get(0)
			.getSeries()
			.size()).isEqualTo(1);
		assertThat(manifest.getArcQueries()
			.getFirst()
			.getPatients()
			.stream()
			.toList()
			.get(0)
			.getStudies()
			.stream()
			.toList()
			.get(0)
			.getSeries()
			.stream()
			.toList()
			.get(0)
			.getInstances()
			.size()).isEqualTo(0);
	}

}
