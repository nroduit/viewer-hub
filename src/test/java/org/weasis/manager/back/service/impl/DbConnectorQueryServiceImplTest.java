package org.weasis.manager.back.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.weasis.manager.back.config.tenant.TenantIdentifierResolver;
import org.weasis.manager.back.enums.ConnectorType;
import org.weasis.manager.back.model.WeasisSearchCriteria;
import org.weasis.manager.back.model.connector.DbConnectorResult;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.model.property.ConnectorProperty;
import org.weasis.manager.back.model.property.DbConnectorProperty;
import org.weasis.manager.back.model.property.DbConnectorQueryProperty;
import org.weasis.manager.back.model.property.WadoConnectorProperty;
import org.weasis.manager.back.service.DbConnectorQueryService;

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
				LocalDate.of(2023, 1, 1), "O", "studyInstanceUid", "studyId", LocalDate.of(2023, 1, 1),
				"accessionNumber", "referringPhysicianName", "studyDescription", "seriesInstanceUid", "modality",
				"seriesDescription", 2, "sopInstanceUid", 1);
		dbConnectorResults.add(dbConnectorResult);

		Mockito
			.when(namedParameterJdbcTemplateMock.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(RowMapper.class)))
			.thenReturn(dbConnectorResults);

		DbConnectorQueryProperty dbConnectorQueryProperty = new DbConnectorQueryProperty("select",
				"accessionNumberColumn", "patientIdColumn", "studyInstanceUidColumn", "serieInstanceUidColumn",
				"sopInstanceUidColumn");
		DbConnectorProperty dbConnectorProperty = new DbConnectorProperty("user", "password", "uri", "driver",
				dbConnectorQueryProperty);
		WadoConnectorProperty wadoConnectorProperty = new WadoConnectorProperty("url", "login", "password",
				"transferSyntaxUid", 0, true, "additionnalParameters", null, new HashMap<>());
		connectorProperty = new ConnectorProperty("idDb", ConnectorType.DB, wadoConnectorProperty, dbConnectorProperty,
				null);

		// Create mocked service
		dbConnectorQueryService = new DbConnectorQueryServiceImpl(currentTenantMock, namedParameterJdbcTemplateMock);
	}

	@Test
	void when_buildingFromStudyAccessionNumbers_with_validData_should_callServices() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> studyAccessionNumbers = new HashSet<>();
		studyAccessionNumbers.add("studyAccessionNumber");

		// Call service
		dbConnectorQueryService.buildFromStudyAccessionNumbersDbConnector(manifest, studyAccessionNumbers,
				connectorProperty);

		// Test results
		Mockito.verify(currentTenantMock, Mockito.times(1)).setCurrentTenant(Mockito.anyString());
		Mockito.verify(namedParameterJdbcTemplateMock, Mockito.times(1))
			.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(BeanPropertyRowMapper.class));
		Mockito.verify(currentTenantMock, Mockito.times(1)).clear();
	}

	@Test
	void when_buildingFromPatientIds_with_validData_should_callServices() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> patientIds = new HashSet<>();
		patientIds.add("patientIds");
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();

		// Call service
		dbConnectorQueryService.buildFromPatientIdsDbConnector(manifest, patientIds, connectorProperty,
				weasisSearchCriteria);

		// Test results
		Mockito.verify(currentTenantMock, Mockito.times(1)).setCurrentTenant(Mockito.anyString());
		Mockito.verify(namedParameterJdbcTemplateMock, Mockito.times(1))
			.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(BeanPropertyRowMapper.class));
		Mockito.verify(currentTenantMock, Mockito.times(1)).clear();
	}

	@Test
	void when_buildingFromStudyInstanceUids_with_validData_should_callServices() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> studyInstanceUids = new HashSet<>();
		studyInstanceUids.add("studyInstanceUids");

		// Call service
		dbConnectorQueryService.buildFromStudyInstanceUidsDbConnector(manifest, studyInstanceUids, connectorProperty);

		// Test results
		Mockito.verify(currentTenantMock, Mockito.times(1)).setCurrentTenant(Mockito.anyString());
		Mockito.verify(namedParameterJdbcTemplateMock, Mockito.times(1))
			.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(BeanPropertyRowMapper.class));
		Mockito.verify(currentTenantMock, Mockito.times(1)).clear();
	}

	@Test
	void when_buildingFromSeriesInstanceUids_with_validData_should_callServices() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> seriesInstanceUids = new HashSet<>();
		seriesInstanceUids.add("seriesInstanceUids");

		// Call service
		dbConnectorQueryService.buildFromSeriesInstanceUidsDbConnector(manifest, seriesInstanceUids, connectorProperty);

		// Test results
		Mockito.verify(currentTenantMock, Mockito.times(1)).setCurrentTenant(Mockito.anyString());
		Mockito.verify(namedParameterJdbcTemplateMock, Mockito.times(1))
			.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(BeanPropertyRowMapper.class));
		Mockito.verify(currentTenantMock, Mockito.times(1)).clear();
	}

	@Test
	void when_buildingFromSopInstanceUids_with_validData_should_callServices() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> sopInstanceUids = new HashSet<>();
		sopInstanceUids.add("sopInstanceUids");

		// Call service
		dbConnectorQueryService.buildFromSopInstanceUidsDbConnector(manifest, sopInstanceUids, connectorProperty);

		// Test results
		Mockito.verify(currentTenantMock, Mockito.times(1)).setCurrentTenant(Mockito.anyString());
		Mockito.verify(namedParameterJdbcTemplateMock, Mockito.times(1))
			.query(Mockito.anyString(), Mockito.any(SqlParameterSource.class),
					Mockito.any(BeanPropertyRowMapper.class));
		Mockito.verify(currentTenantMock, Mockito.times(1)).clear();
	}

}
