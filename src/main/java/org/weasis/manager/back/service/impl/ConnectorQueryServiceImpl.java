package org.weasis.manager.back.service.impl;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.config.properties.ConnectorConfigurationProperties;
import org.weasis.manager.back.controller.exception.TechnicalException;
import org.weasis.manager.back.enums.ConnectorType;
import org.weasis.manager.back.enums.QueryLevelType;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.model.property.ConnectorProperty;
import org.weasis.manager.back.service.ConnectorQueryService;
import org.weasis.manager.back.service.DbConnectorQueryService;
import org.weasis.manager.back.service.DicomConnectorQueryService;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ConnectorQueryServiceImpl implements ConnectorQueryService {

	private final ConnectorConfigurationProperties connectorConfigurationProperties;

	final DbConnectorQueryService dbConnectorQueryService;

	final DicomConnectorQueryService dicomConnectorQueryService;

	@Autowired
	public ConnectorQueryServiceImpl(final ConnectorConfigurationProperties connectorConfigurationProperties,
			final DbConnectorQueryService dbConnectorQueryService,
			final DicomConnectorQueryService dicomConnectorQueryService) {
		this.connectorConfigurationProperties = connectorConfigurationProperties;
		this.dbConnectorQueryService = dbConnectorQueryService;
		this.dicomConnectorQueryService = dicomConnectorQueryService;
	}

	@Override
	public void buildFromPatientIds(Manifest manifest, Set<String> patientIds, @Valid SearchCriteria searchCriteria) {
		// Retrieve default or specific connectors
		retrieveConnectors(searchCriteria.getArchive()).forEach(connector -> {
			if (!connector.getSearchCriteria().getDeactivated().contains(QueryLevelType.PATIENT_ID)) {
				if (Objects.equals(ConnectorType.DB, connector.getType())) {
					dbConnectorQueryService.buildFromPatientIdsDbConnector(manifest, patientIds, connector,
							searchCriteria);
				}
				else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
					dicomConnectorQueryService.buildFromPatientIdsDicomConnector(manifest, patientIds, connector,
							searchCriteria);				}
			}
		});
	}

	@Override
	public void buildFromStudyInstanceUids(Manifest manifest, Set<String> studyInstanceUids,
										   LinkedHashSet<String> archives) {
		// Retrieve default or specific connectors
		retrieveConnectors(archives).forEach(connector -> {
			if (!connector.getSearchCriteria().getDeactivated().contains(QueryLevelType.STUDY_INSTANCE_UID)) {
				if (Objects.equals(ConnectorType.DB, connector.getType())) {
					dbConnectorQueryService.buildFromStudyInstanceUidsDbConnector(manifest, studyInstanceUids,
							connector);
				}
				else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
					dicomConnectorQueryService.buildFromStudyInstanceUidsDicomConnector(manifest, studyInstanceUids,
							connector);
				}
			}
		});
	}

	@Override
	public void buildFromStudyAccessionNumbers(Manifest manifest, Set<String> studyAccessionNumbers,
											   LinkedHashSet<String> archives) {
		// Retrieve default or specific connectors
		retrieveConnectors(archives).forEach(connector -> {
			if (!connector.getSearchCriteria().getDeactivated().contains(QueryLevelType.STUDY_ACCESSION_NUMBER)) {
				if (Objects.equals(ConnectorType.DB, connector.getType())) {
					dbConnectorQueryService.buildFromStudyAccessionNumbersDbConnector(manifest, studyAccessionNumbers,
							connector);
				}
				else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
					dicomConnectorQueryService.buildFromStudyAccessionNumbersDicomConnector(manifest,
							studyAccessionNumbers, connector);
				}
			}
		});
	}

	@Override
	public void buildFromSeriesInstanceUids(Manifest manifest, Set<String> seriesInstanceUids,
			LinkedHashSet<String> archives) {
		// Retrieve default or specific connectors
		retrieveConnectors(archives).forEach(connector -> {
			if (!connector.getSearchCriteria().getDeactivated().contains(QueryLevelType.SERIE_INSTANCE_UID)) {
				if (Objects.equals(ConnectorType.DB, connector.getType())) {
					dbConnectorQueryService.buildFromSeriesInstanceUidsDbConnector(manifest, seriesInstanceUids,
							connector);
				}
				else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
					dicomConnectorQueryService.buildFromSeriesInstanceUidsDicomConnector(manifest, seriesInstanceUids,
							connector);
				}
			}
		});
	}

	@Override
	public void buildFromSopInstanceUids(Manifest manifest, Set<String> sopInstanceUids,
			LinkedHashSet<String> archives) {
		// Retrieve default or specific connectors
		retrieveConnectors(archives).forEach(connector -> {
			if (!connector.getSearchCriteria().getDeactivated().contains(QueryLevelType.SOP_INSTANCE_UID)) {
				if (Objects.equals(ConnectorType.DB, connector.getType())) {
					dbConnectorQueryService.buildFromSopInstanceUidsDbConnector(manifest, sopInstanceUids, connector);
				}
				else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
					dicomConnectorQueryService.buildFromSopInstanceUidsDicomConnector(manifest, sopInstanceUids,
							connector);
				}
			}
		});
	}

	/**
	 * Retrieve the connector properties from the list of archives id in parameter
	 * @param archives Archive to evaluate
	 * @return List of connector properties
	 */
	LinkedHashSet<ConnectorProperty> retrieveConnectors(LinkedHashSet<String> archives) {
		// If archive list empty: parse defined default ordered connectors config
		// otherwise parse requested archives
		return archives.isEmpty() ? new LinkedHashSet<>(connectorConfigurationProperties.getConnectors().values())
				: archives.stream()
					.map(archive -> connectorConfigurationProperties.getConnectors()
						.values()
						.stream()
						.filter(c -> Objects.equals(c.getId(), archive))
						.findFirst()
						.orElseThrow(() -> new TechnicalException("Connector id not existing:" + archive)))
					.collect(Collectors.toCollection(LinkedHashSet::new));
	}

}
