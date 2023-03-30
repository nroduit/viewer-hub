package org.weasis.manager.back.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.dcm4che3.data.Attributes;
import org.dcm4che3.data.Tag;
import org.dcm4che3.data.VR;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.weasis.dicom.op.CFind;
import org.weasis.dicom.param.DicomState;
import org.weasis.manager.back.enums.ConnectorType;
import org.weasis.manager.back.model.WeasisSearchCriteria;
import org.weasis.manager.back.model.manifest.DicomPatientSex;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.model.property.ConnectorProperty;
import org.weasis.manager.back.model.property.DbConnectorProperty;
import org.weasis.manager.back.model.property.DbConnectorQueryProperty;
import org.weasis.manager.back.model.property.DicomConnectorProperty;
import org.weasis.manager.back.model.property.WadoConnectorProperty;
import org.weasis.manager.back.service.DicomConnectorQueryService;

@ExtendWith(MockitoExtension.class)
@Slf4j
class DicomConnectorQueryServiceImplTest {

	private DicomConnectorQueryService dicomConnectorQueryService;

	private ConnectorProperty connectorProperty;

	private MockedStatic<CFind> cFindMock;

	@BeforeEach
	public void setUp() {
		// Mock
		DbConnectorQueryProperty dbConnectorQueryProperty = new DbConnectorQueryProperty("select",
				"accessionNumberColumn", "patientIdColumn", "studyInstanceUidColumn", "serieInstanceUidColumn",
				"sopInstanceUidColumn");
		DbConnectorProperty dbConnectorProperty = new DbConnectorProperty("user", "password", "uri", "driver",
				dbConnectorQueryProperty);
		WadoConnectorProperty wadoConnectorProperty = new WadoConnectorProperty("url", "login", "password",
				"transferSyntaxUid", 0, true, "additionnalParameters", null, new HashMap<>());
		DicomConnectorProperty dicomConnectorProperty = new DicomConnectorProperty("callingAet", "aet", "host", 1, null,
				null, null);
		connectorProperty = new ConnectorProperty("idDicom", ConnectorType.DICOM, wadoConnectorProperty,
				dbConnectorProperty, dicomConnectorProperty);
		cFindMock = Mockito.mockStatic(CFind.class);
		DicomState dicomState = new DicomState();
		Attributes attributes = new Attributes();
		attributes.setValue(Tag.PatientID, VR.LO, "patientId");
		attributes.setValue(Tag.PatientSex, VR.CS, "O");
		dicomState.getDicomRSP().add(attributes);
		cFindMock
			.when(() -> CFind.process(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.eq(0), Mockito.any(),
					Mockito.any()))
			.thenReturn(dicomState);

		// Create mocked service
		dicomConnectorQueryService = new DicomConnectorQueryServiceImpl();
	}

	@AfterEach
	void tearDown() {
		// Close static mock
		if (cFindMock != null) {
			cFindMock.close();
		}
	}

	@Test
	void when_buildingFromStudyAccessionNumbers_with_validData_should_addCorrectValuesInManifest() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> studyAccessionNumbers = new HashSet<>();
		studyAccessionNumbers.add("studyAccessionNumber");

		// Call service
		dicomConnectorQueryService.buildFromStudyAccessionNumbersDicomConnector(manifest, studyAccessionNumbers,
				connectorProperty);

		// Test results
		assertEquals("patientId", new ArrayList<>(manifest.getArcQueries().get(0).getPatients()).get(0).getPatientID());
		assertEquals("idDicom", manifest.getArcQueries().get(0).getArcId());
		assertEquals(DicomPatientSex.O,
				new ArrayList<>(manifest.getArcQueries().get(0).getPatients()).get(0).getPatientSex());
	}

	@Test
	void when_buildingFromPatientIds_with_validData_should_addCorrectValuesInManifest() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> patientIds = new HashSet<>();
		patientIds.add("patientId");
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();

		// Call service
		dicomConnectorQueryService.buildFromPatientIdsDicomConnector(manifest, patientIds, connectorProperty,
				weasisSearchCriteria);

		// Test results
		assertEquals("patientId", new ArrayList<>(manifest.getArcQueries().get(0).getPatients()).get(0).getPatientID());
		assertEquals("idDicom", manifest.getArcQueries().get(0).getArcId());
		assertEquals(DicomPatientSex.O,
				new ArrayList<>(manifest.getArcQueries().get(0).getPatients()).get(0).getPatientSex());
	}

	@Test
	void when_buildingFromStudyInstanceUids_with_validData_should_addCorrectValuesInManifest() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> studyInstanceUids = new HashSet<>();
		studyInstanceUids.add("studyInstanceUid");

		// Call service
		dicomConnectorQueryService.buildFromStudyInstanceUidsDicomConnector(manifest, studyInstanceUids,
				connectorProperty);

		// Test results
		assertEquals("patientId", new ArrayList<>(manifest.getArcQueries().get(0).getPatients()).get(0).getPatientID());
		assertEquals("idDicom", manifest.getArcQueries().get(0).getArcId());
		assertEquals(DicomPatientSex.O,
				new ArrayList<>(manifest.getArcQueries().get(0).getPatients()).get(0).getPatientSex());
	}

	@Test
	void when_buildingFromSeriesInstanceUids_with_validData_should_addCorrectValuesInManifest() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> seriesInstanceUids = new HashSet<>();
		seriesInstanceUids.add("seriesInstanceUid");

		// Call service
		dicomConnectorQueryService.buildFromSeriesInstanceUidsDicomConnector(manifest, seriesInstanceUids,
				connectorProperty);

		// Test results
		assertEquals("patientId", new ArrayList<>(manifest.getArcQueries().get(0).getPatients()).get(0).getPatientID());
		assertEquals("idDicom", manifest.getArcQueries().get(0).getArcId());
		assertEquals(DicomPatientSex.O,
				new ArrayList<>(manifest.getArcQueries().get(0).getPatients()).get(0).getPatientSex());
	}

	@Test
	void when_buildingFromSopInstanceUids_with_validData_should_addCorrectValuesInManifest() {
		// Init data
		Manifest manifest = new Manifest();
		Set<String> sopInstanceUids = new HashSet<>();
		sopInstanceUids.add("sopInstanceUid");

		// Call service
		dicomConnectorQueryService.buildFromSopInstanceUidsDicomConnector(manifest, sopInstanceUids, connectorProperty);

		// Test results
		assertEquals("patientId", new ArrayList<>(manifest.getArcQueries().get(0).getPatients()).get(0).getPatientID());
		assertEquals("idDicom", manifest.getArcQueries().get(0).getArcId());
		assertEquals(DicomPatientSex.O,
				new ArrayList<>(manifest.getArcQueries().get(0).getPatients()).get(0).getPatientSex());
	}

}
