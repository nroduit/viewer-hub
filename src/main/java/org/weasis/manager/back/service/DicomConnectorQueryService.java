package org.weasis.manager.back.service;

import java.util.List;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.model.property.ConnectorProperty;

public interface DicomConnectorQueryService {

  void buildFromSopInstanceUidsDicomConnector(Manifest manifest, List<String> sopInstanceUids, ConnectorProperty connector);

  void buildFromPatientIdsDicomConnector(Manifest manifest, List<String> patientIds, ConnectorProperty connector);

  void buildFromStudyInstanceUidsDicomConnector(Manifest manifest, List<String> studyInstanceUids, ConnectorProperty connector);

  void buildFromStudyAccessionNumbersDicomConnector(Manifest manifest, List<String> studyAccessionNumbers, ConnectorProperty connector);

  void buildFromSeriesInstanceUidsDicomConnector(Manifest manifest, List<String> seriesInstanceUids, ConnectorProperty connector);
}
