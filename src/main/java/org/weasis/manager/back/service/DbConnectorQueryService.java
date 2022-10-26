package org.weasis.manager.back.service;

import java.util.Set;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.model.property.ConnectorProperty;

public interface DbConnectorQueryService {

	void buildFromPatientIdsDbConnector(Manifest manifest, Set<String> patientIds, ConnectorProperty connector,
			SearchCriteria searchCriteria);

	void buildFromStudyInstanceUidsDbConnector(Manifest manifest, Set<String> studyInstanceUids,
			ConnectorProperty connector);

	void buildFromStudyAccessionNumbersDbConnector(Manifest manifest, Set<String> studyAccessionNumbers,
			ConnectorProperty connector);

	void buildFromSeriesInstanceUidsDbConnector(Manifest manifest, Set<String> seriesInstanceUids,
			ConnectorProperty connector);

	void buildFromSopInstanceUidsDbConnector(Manifest manifest, Set<String> sopInstanceUids,
			ConnectorProperty connector);

}
