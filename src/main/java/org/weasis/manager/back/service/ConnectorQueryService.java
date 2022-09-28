package org.weasis.manager.back.service;

import java.util.List;
import org.weasis.manager.back.model.manifest.Manifest;

/**
 * Used to make requests to the different configured connectors
 */
public interface ConnectorQueryService {

	void buildFromPatientIds(Manifest manifest,List<String> patientIds);

	void buildFromStudyInstanceUids(Manifest manifest,List<String> studyInstanceUids);

	void buildFromStudyAccessionNumbers(Manifest manifest,List<String> studyAccessionNumbers);

	void buildFromSeriesInstanceUids(Manifest manifest,List<String> seriesInstanceUids);

	void buildFromSopInstanceUids(Manifest manifest,List<String> sopInstanceUids);

}
