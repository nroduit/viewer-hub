package org.weasis.manager.back.service;

import java.util.Set;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.model.property.ConnectorProperty;

public interface DicomConnectorQueryService {

	void buildFromSopInstanceUidsDicomConnector(Manifest manifest, Set<String> sopInstanceUids,
			ConnectorProperty connector);

	void buildFromPatientIdsDicomConnector(Manifest manifest, Set<String> patientIds, ConnectorProperty connector,
			SearchCriteria searchCriteria);

	void buildFromStudyInstanceUidsDicomConnector(Manifest manifest, Set<String> studyInstanceUids,
			ConnectorProperty connector);

	void buildFromStudyAccessionNumbersDicomConnector(Manifest manifest, Set<String> studyAccessionNumbers,
			ConnectorProperty connector);

	void buildFromSeriesInstanceUidsDicomConnector(Manifest manifest, Set<String> seriesInstanceUids,
			ConnectorProperty connector);

}
