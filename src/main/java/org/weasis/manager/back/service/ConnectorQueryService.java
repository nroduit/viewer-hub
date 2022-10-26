package org.weasis.manager.back.service;

import java.util.Set;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;

/**
 * Used to make requests to the different configured connectors
 */
public interface ConnectorQueryService {

	void buildFromPatientIds(Manifest manifest, Set<String> patientIds, SearchCriteria searchCriteria);

	void buildFromStudyInstanceUids(Manifest manifest, Set<String> studyInstanceUids, Set<String> archives);

	void buildFromStudyAccessionNumbers(Manifest manifest, Set<String> studyAccessionNumbers, Set<String> archives);

	void buildFromSeriesInstanceUids(Manifest manifest, Set<String> seriesInstanceUids, Set<String> archives);

	void buildFromSopInstanceUids(Manifest manifest, Set<String> sopInstanceUids, Set<String> archives);

}
