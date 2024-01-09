package org.weasis.manager.back.service;

import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.model.property.ConnectorProperty;

import java.util.Set;

/**
 * Used to make requests to the different configured Dicom connectors
 */
public interface DicomConnectorQueryService {

	/**
	 * Fill manifest from patients ids requests with dicom connector
	 *
	 * @param manifest       Manifest to fill
	 * @param patientIds     Patient ids to look for
	 * @param connector      Connector properties
	 * @param searchCriteria Search criteria
	 */
	void buildFromPatientIdsDicomConnector(Manifest manifest, Set<String> patientIds, ConnectorProperty connector,
										   SearchCriteria searchCriteria);

	/**
	 * Fill manifest from study instance uids requests with dicom connector
	 * @param manifest Manifest to fill
	 * @param studyInstanceUids Study instance uids to look for
	 * @param connector Connector properties
	 */
	void buildFromStudyInstanceUidsDicomConnector(Manifest manifest, Set<String> studyInstanceUids,
			ConnectorProperty connector);

	/**
	 * Fill manifest from study accession numbers requests with dicom connector
	 * @param manifest Manifest to fill
	 * @param studyAccessionNumbers Study accession numbers to look for
	 * @param connector Connector properties
	 */
	void buildFromStudyAccessionNumbersDicomConnector(Manifest manifest, Set<String> studyAccessionNumbers,
			ConnectorProperty connector);

	/**
	 * Fill manifest from serie instance uids requests with dicom connector
	 * @param manifest Manifest to fill
	 * @param seriesInstanceUids Serie instance uids numbers to look for
	 * @param connector Connector properties
	 */
	void buildFromSeriesInstanceUidsDicomConnector(Manifest manifest, Set<String> seriesInstanceUids,
			ConnectorProperty connector);

	/**
	 * Fill manifest from sop instance uids requests with dicom connector
	 * @param manifest Manifest to fill
	 * @param sopInstanceUids Sop instance uids numbers to look for
	 * @param connector Connector properties
	 */
	void buildFromSopInstanceUidsDicomConnector(Manifest manifest, Set<String> sopInstanceUids,
			ConnectorProperty connector);

}
