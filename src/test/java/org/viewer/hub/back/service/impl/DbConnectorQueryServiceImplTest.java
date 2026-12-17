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

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.viewer.hub.back.config.tenant.TenantIdentifierResolver;
import org.viewer.hub.back.enums.ConnectorType;
import org.viewer.hub.back.model.connector.DbConnectorResult;
import org.viewer.hub.back.model.manifest.Manifest;
import org.viewer.hub.back.model.property.*;
import org.viewer.hub.back.model.searchcriteria.ArchiveSearchCriteria;
import org.viewer.hub.back.service.DbConnectorQueryService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
@Slf4j
class DbConnectorQueryServiceImplTest {

	private final NamedParameterJdbcTemplate namedParameterJdbcTemplateMock = Mockito
		.mock(NamedParameterJdbcTemplate.class);

	private final TenantIdentifierResolver currentTenantMock = Mockito.mock(TenantIdentifierResolver.class);

	private DbConnectorQueryService dbConnectorQueryService;

	private ConnectorProperty connectorProperty;

	@BeforeEach
	public void setUp() {
		// Mock
		List<DbConnectorResult> dbConnectorResults = new ArrayList<>();
		DbConnectorResult dbConnectorResult = new DbConnectorResult("patientName", "patientId",
				LocalDate.of(2023, 1, 1), "O", "studyInstanceUid", "studyId", LocalDateTime.of(2023, 1, 1, 23, 55, 0),
				"accessionNumber", "referringPhysicianName", "studyDescription", "seriesInstanceUid", "modality",
				LocalDateTime.of(2025, 1, 1, 23, 59, 0), "seriesDescription", 2, "sopInstanceUid", "sopClassUid", 1);
		dbConnectorResults.add(dbConnectorResult);

		Mockito
			.when(this.namedParameterJdbcTemplateMock.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(RowMapper.class)))
			.thenReturn(dbConnectorResults);

		DbConnectorQueryProperty dbConnectorQueryProperty = new DbConnectorQueryProperty("select",
				"accessionNumberColumn", "patientIdColumn", "studyInstanceUidColumn", "serieInstanceUidColumn",
				"sopInstanceUidColumn");
		DbConnectorProperty dbConnectorProperty = DbConnectorProperty.builder()
			.user("user")
			.password("password")
			.uri("uri")
			.driver("driver")
			.query(dbConnectorQueryProperty)
			.build();

		this.connectorProperty = ConnectorProperty.builder()
			.id("idDb")
			.type(ConnectorType.DB)
			.searchCriteria(new SearchCriteriaProperty(new HashSet<>()))
			.weasis(WeasisConnectorProperty.builder()
				.manifest(WeasisManifestConnectorProperty.builder().build())
				.build())
			.dbConnector(dbConnectorProperty)
			.build();

		// Create mocked service
		this.dbConnectorQueryService = new DbConnectorQueryServiceImpl(this.currentTenantMock,
				this.namedParameterJdbcTemplateMock);
	}

	@Test
	void when_buildingFromStudyAccessionNumbers_with_validData_should_callServices() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> studyAccessionNumbers = new HashSet<>();
		studyAccessionNumbers.add("studyAccessionNumber");

		// Call service
		this.dbConnectorQueryService.retrievePatientsFromStudyAccessionNumbersDbConnector(studyAccessionNumbers,
				this.connectorProperty);

		// Test results
		Mockito.verify(this.currentTenantMock, Mockito.times(1)).setCurrentTenant(Mockito.anyString());
		Mockito.verify(this.namedParameterJdbcTemplateMock, Mockito.times(1))
			.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(BeanPropertyRowMapper.class));
		Mockito.verify(this.currentTenantMock, Mockito.times(1)).clear();
	}

	@Test
	void when_buildingFromPatientIds_with_validData_should_callServices() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> patientIds = new HashSet<>();
		patientIds.add("patientIds");
		ArchiveSearchCriteria archiveSearchCriteria = new ArchiveSearchCriteria();

		// Call service
		this.dbConnectorQueryService.retrievePatientsFromPatientIdsDbConnector(patientIds, this.connectorProperty);

		// Test results
		Mockito.verify(this.currentTenantMock, Mockito.times(1)).setCurrentTenant(Mockito.anyString());
		Mockito.verify(this.namedParameterJdbcTemplateMock, Mockito.times(1))
			.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(BeanPropertyRowMapper.class));
		Mockito.verify(this.currentTenantMock, Mockito.times(1)).clear();
	}

	@Test
	void when_buildingFromStudyInstanceUids_with_validData_should_callServices() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> studyInstanceUids = new HashSet<>();
		studyInstanceUids.add("studyInstanceUids");

		// Call service
		this.dbConnectorQueryService.retrievePatientsFromStudyInstanceUidsDbConnector(studyInstanceUids,
				this.connectorProperty);

		// Test results
		Mockito.verify(this.currentTenantMock, Mockito.times(1)).setCurrentTenant(Mockito.anyString());
		Mockito.verify(this.namedParameterJdbcTemplateMock, Mockito.times(1))
			.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(BeanPropertyRowMapper.class));
		Mockito.verify(this.currentTenantMock, Mockito.times(1)).clear();
	}

	@Test
	void when_buildingFromSeriesInstanceUids_with_validData_should_callServices() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> seriesInstanceUids = new HashSet<>();
		seriesInstanceUids.add("seriesInstanceUids");

		// Call service
		this.dbConnectorQueryService.retrievePatientsFromSeriesInstanceUidsDbConnector(seriesInstanceUids,
				this.connectorProperty);

		// Test results
		Mockito.verify(this.currentTenantMock, Mockito.times(1)).setCurrentTenant(Mockito.anyString());
		Mockito.verify(this.namedParameterJdbcTemplateMock, Mockito.times(1))
			.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(BeanPropertyRowMapper.class));
		Mockito.verify(this.currentTenantMock, Mockito.times(1)).clear();
	}

	@Test
	void when_buildingFromSopInstanceUids_with_validData_should_callServices() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> sopInstanceUids = new HashSet<>();
		sopInstanceUids.add("sopInstanceUids");

		// Call service
		this.dbConnectorQueryService.retrievePatientsFromSopInstanceUidsDbConnector(sopInstanceUids,
				this.connectorProperty);

		// Test results
		Mockito.verify(this.currentTenantMock, Mockito.times(1)).setCurrentTenant(Mockito.anyString());
		Mockito.verify(this.namedParameterJdbcTemplateMock, Mockito.times(1))
			.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(BeanPropertyRowMapper.class));
		Mockito.verify(this.currentTenantMock, Mockito.times(1)).clear();
	}

	@Test
	void when_queryFails_should_routeBackToViewerHubDatabase() {
		// Init data: real tenant, failing connector database
		TenantIdentifierResolver tenant = new TenantIdentifierResolver();
		DbConnectorQueryService service = new DbConnectorQueryServiceImpl(tenant, this.namedParameterJdbcTemplateMock);
		Mockito
			.when(this.namedParameterJdbcTemplateMock.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(RowMapper.class)))
			.thenAnswer(invocation -> {
				// The query runs on the connector database
				Assertions.assertEquals("idDb", tenant.getCurrentTenant());
				throw new DataAccessResourceFailureException("connector database not reachable");
			});

		// Call service: the failure is not hidden
		Set<String> patientIds = Set.of("patientId");
		Assertions.assertThrows(DataAccessResourceFailureException.class,
				() -> service.retrievePatientsFromPatientIdsDbConnector(patientIds, this.connectorProperty));

		// Test results: the next request of this thread uses the viewer-hub database
		Assertions.assertNull(tenant.getCurrentTenant());
	}

}
