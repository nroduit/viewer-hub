package org.weasis.manager.back.service;

import java.util.List;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.model.property.ConnectorProperty;

public interface DbConnectorQueryService {

  void buildFromPatientIdsDbConnector(Manifest manifest, List<String> patientIds, ConnectorProperty connector);

  void buildFromStudyInstanceUidsDbConnector(Manifest manifest, List<String> studyInstanceUids, ConnectorProperty connector);

  void buildFromStudyAccessionNumbersDbConnector(Manifest manifest, List<String> studyAccessionNumbers, ConnectorProperty connector);

  void buildFromSeriesInstanceUidsDbConnector(Manifest manifest, List<String> seriesInstanceUids, ConnectorProperty connector);

  void buildFromSopInstanceUidsDbConnector(Manifest manifest, List<String> sopInstanceUids, ConnectorProperty connector);
}
