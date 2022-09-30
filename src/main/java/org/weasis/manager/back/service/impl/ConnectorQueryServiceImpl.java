package org.weasis.manager.back.service.impl;

import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.config.tenant.ConnectorConfigurationProperties;
import org.weasis.manager.back.enums.ConnectorType;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.service.ConnectorQueryService;
import org.weasis.manager.back.service.DbConnectorQueryService;
import org.weasis.manager.back.service.DicomConnectorQueryService;

@Service
@Slf4j
public class ConnectorQueryServiceImpl implements ConnectorQueryService {

	private final ConnectorConfigurationProperties connectorConfigurationProperties;

	final DbConnectorQueryService dbConnectorQueryService;

	final DicomConnectorQueryService dicomConnectorQueryService;

	@Autowired
	public ConnectorQueryServiceImpl(final ConnectorConfigurationProperties connectorConfigurationProperties,
	final DbConnectorQueryService dbConnectorQueryService, final DicomConnectorQueryService dicomConnectorQueryService) {
		this.connectorConfigurationProperties = connectorConfigurationProperties;
		this.dbConnectorQueryService = dbConnectorQueryService;
		this.dicomConnectorQueryService = dicomConnectorQueryService;
	}

	@Override
	public void buildFromPatientIds(Manifest manifest, List<String> patientIds) {
		connectorConfigurationProperties.getConnectors().values().forEach(connector -> {
			if (Objects.equals(ConnectorType.DB, connector.getType())) {
				dbConnectorQueryService.buildFromPatientIdsDbConnector(manifest, patientIds, connector);
			}
			else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
				dicomConnectorQueryService.buildFromPatientIdsDicomConnector(manifest, patientIds, connector);
			}
		});
	}

	@Override
	public void buildFromStudyInstanceUids(Manifest manifest, List<String> studyInstanceUids) {
		connectorConfigurationProperties.getConnectors().values().forEach(connector -> {
			if (Objects.equals(ConnectorType.DB, connector.getType())) {
				dbConnectorQueryService.buildFromStudyInstanceUidsDbConnector(manifest, studyInstanceUids, connector);
			}
			else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
				dicomConnectorQueryService.buildFromStudyInstanceUidsDicomConnector(manifest, studyInstanceUids, connector);
			}
		});
	}

	@Override
	public void buildFromStudyAccessionNumbers(Manifest manifest, List<String> studyAccessionNumbers) {
		connectorConfigurationProperties.getConnectors().values().forEach(connector -> {
			if (Objects.equals(ConnectorType.DB, connector.getType())) {
				dbConnectorQueryService.buildFromStudyAccessionNumbersDbConnector(manifest, studyAccessionNumbers, connector);
			}
			else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
				dicomConnectorQueryService.buildFromStudyAccessionNumbersDicomConnector(manifest, studyAccessionNumbers, connector);
			}
		});
	}

	@Override
	public void buildFromSeriesInstanceUids(Manifest manifest, List<String> seriesInstanceUids) {
		connectorConfigurationProperties.getConnectors().values().forEach(connector -> {
			if (Objects.equals(ConnectorType.DB, connector.getType())) {
				dbConnectorQueryService.buildFromSeriesInstanceUidsDbConnector(manifest, seriesInstanceUids, connector);
			}
			else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
				dicomConnectorQueryService.buildFromSeriesInstanceUidsDicomConnector(manifest, seriesInstanceUids, connector);
			}
		});
	}

	@Override
	public void buildFromSopInstanceUids(Manifest manifest, List<String> sopInstanceUids) {
		connectorConfigurationProperties.getConnectors().values().forEach(connector -> {
			if (Objects.equals(ConnectorType.DB, connector.getType())) {
				dbConnectorQueryService.buildFromSopInstanceUidsDbConnector(manifest, sopInstanceUids, connector);
			}
			else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
				dicomConnectorQueryService.buildFromSopInstanceUidsDicomConnector(manifest, sopInstanceUids, connector);
			}
		});
	}


}
