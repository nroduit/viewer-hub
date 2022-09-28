package org.weasis.manager.back.service.impl;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.dcm4che3.data.Attributes;
import org.dcm4che3.data.Tag;
import org.dcm4che3.net.service.QueryRetrieveLevel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Service;
import org.weasis.dicom.op.CFind;
import org.weasis.dicom.param.DicomNode;
import org.weasis.dicom.param.DicomParam;
import org.weasis.dicom.param.DicomState;
import org.weasis.manager.back.config.tenant.ConnectorConfigurationProperties;
import org.weasis.manager.back.config.tenant.TenantIdentifierResolver;
import org.weasis.manager.back.constant.QueryConstant;
import org.weasis.manager.back.enums.ConnectorType;
import org.weasis.manager.back.enums.SearchCriteriaType;
import org.weasis.manager.back.model.connector.DbConnectorResult;
import org.weasis.manager.back.model.manifest.DicomPatientSex;
import org.weasis.manager.back.model.manifest.Instance;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.model.manifest.Patient;
import org.weasis.manager.back.model.manifest.Serie;
import org.weasis.manager.back.model.manifest.Study;
import org.weasis.manager.back.model.property.ConnectorProperty;
import org.weasis.manager.back.service.ConnectorQueryService;
import org.weasis.manager.back.util.DateTimeUtil;

@Service
@Slf4j
public class ConnectorQueryServiceImpl implements ConnectorQueryService {

	private final ConnectorConfigurationProperties connectorConfigurationProperties;

	private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

	private final TenantIdentifierResolver currentTenant;

	@Autowired
	public ConnectorQueryServiceImpl(final ConnectorConfigurationProperties connectorConfigurationProperties,
			final TenantIdentifierResolver currentTenant, final NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
		this.connectorConfigurationProperties = connectorConfigurationProperties;
		this.currentTenant = currentTenant;
		this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
	}

	@Override
	public void buildFromPatientIds(Manifest manifest, List<String> patientIds) {
		connectorConfigurationProperties.getConnectors().values().forEach(connector -> {
			if (Objects.equals(ConnectorType.DB, connector.getType())) {
				buildFromPatientIdsDbConnector(manifest, patientIds, connector);
			}
			else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
				buildFromPatientIdsDicomConnector(manifest, patientIds, connector);
			}
		});
	}

	@Override
	public void buildFromStudyInstanceUids(Manifest manifest, List<String> studyInstanceUids) {
		connectorConfigurationProperties.getConnectors().values().forEach(connector -> {
			if (Objects.equals(ConnectorType.DB, connector.getType())) {
				buildFromStudyInstanceUidsDbConnector(manifest, studyInstanceUids, connector);
			}
			else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
				buildFromStudyInstanceUidsDicomConnector(manifest, studyInstanceUids, connector);
			}
		});
	}

	@Override
	public void buildFromStudyAccessionNumbers(Manifest manifest, List<String> studyAccessionNumbers) {
		connectorConfigurationProperties.getConnectors().values().forEach(connector -> {
			if (Objects.equals(ConnectorType.DB, connector.getType())) {
				buildFromStudyAccessionNumbersDbConnector(manifest, studyAccessionNumbers, connector);
			}
			else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
				buildFromStudyAccessionNumbersDicomConnector(manifest, studyAccessionNumbers, connector);
			}
		});
	}

	@Override
	public void buildFromSeriesInstanceUids(Manifest manifest, List<String> seriesInstanceUids) {
		connectorConfigurationProperties.getConnectors().values().forEach(connector -> {
			if (Objects.equals(ConnectorType.DB, connector.getType())) {
				buildFromSeriesInstanceUidsDbConnector(manifest, seriesInstanceUids, connector);
			}
			else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
				buildFromSeriesInstanceUidsDicomConnector(manifest, seriesInstanceUids, connector);
			}
		});
	}

	@Override
	public void buildFromSopInstanceUids(Manifest manifest, List<String> sopInstanceUids) {
		connectorConfigurationProperties.getConnectors().values().forEach(connector -> {
			if (Objects.equals(ConnectorType.DB, connector.getType())) {
				buildFromSopInstanceUidsDbConnector(manifest, sopInstanceUids, connector);
			}
			else if (Objects.equals(ConnectorType.DICOM, connector.getType())) {
				buildFromSopInstanceUidsDicomConnector(manifest, sopInstanceUids, connector);
			}
		});
	}

	private void buildFromStudyAccessionNumbersDbConnector(Manifest manifest, List<String> studyAccessionNumbers,
			ConnectorProperty connector) {
		Set<Patient> patientsFound = retrieveDbConnectorResults(connector, QueryConstant.PARAM_ACCESSION_NUMBERS,
				studyAccessionNumbers, connector.getDbConnector().getQuery().getAccessionNumberColumn(),
				QueryConstant.IN_ACCESSION_NUMBER);

		// Update manifest with patients found
		manifest.update(patientsFound, connector);
	}

	private void buildFromStudyAccessionNumbersDicomConnector(Manifest manifest, List<String> studyAccessionNumbers,
			ConnectorProperty connector) {
		Set<Patient> patientsFound = retrieveDicomConnectorResults(connector, studyAccessionNumbers,
				SearchCriteriaType.ACCESSION_NUMBER);

		// Update manifest with patients found
		manifest.update(patientsFound, connector);
	}

	private void buildFromPatientIdsDbConnector(Manifest manifest, List<String> patientIds,
			ConnectorProperty connector) {
		Set<Patient> patientsFound = retrieveDbConnectorResults(connector, QueryConstant.PARAM_PATIENT_IDS, patientIds,
				connector.getDbConnector().getQuery().getPatientIdColumn(), QueryConstant.IN_PATIENT_ID);

		// Update manifest with patients found
		manifest.update(patientsFound, connector);
	}

	private void buildFromPatientIdsDicomConnector(Manifest manifest, List<String> patientIds,
			ConnectorProperty connector) {
		Set<Patient> patientsFound = retrieveDicomConnectorResults(connector, patientIds,
				SearchCriteriaType.PATIENT_ID);

		// Update manifest with patients found
		manifest.update(patientsFound, connector);
	}

	private void buildFromStudyInstanceUidsDbConnector(Manifest manifest, List<String> studyInstanceUids,
			ConnectorProperty connector) {
		Set<Patient> patientsFound = retrieveDbConnectorResults(connector, QueryConstant.PARAM_STUDY_INSTANCE_UIDS,
				studyInstanceUids, connector.getDbConnector().getQuery().getStudyInstanceUidColumn(),
				QueryConstant.IN_STUDY_INSTANCE_UID);

		// Update manifest with patients found
		manifest.update(patientsFound, connector);
	}

	private void buildFromStudyInstanceUidsDicomConnector(Manifest manifest, List<String> studyInstanceUids,
			ConnectorProperty connector) {
		Set<Patient> patientsFound = retrieveDicomConnectorResults(connector, studyInstanceUids,
				SearchCriteriaType.STUDY_INSTANCE_UID);

		// Update manifest with patients found
		manifest.update(patientsFound, connector);
	}

	private void buildFromSeriesInstanceUidsDbConnector(Manifest manifest, List<String> seriesInstanceUids,
			ConnectorProperty connector) {
		Set<Patient> patientsFound = retrieveDbConnectorResults(connector, QueryConstant.PARAM_SERIE_INSTANCE_UIDS,
				seriesInstanceUids, connector.getDbConnector().getQuery().getSerieInstanceUidColumn(),
				QueryConstant.IN_SERIE_INSTANCE_UID);

		// Update manifest with patients found
		manifest.update(patientsFound, connector);
	}

	private void buildFromSeriesInstanceUidsDicomConnector(Manifest manifest, List<String> seriesInstanceUids,
			ConnectorProperty connector) {
		Set<Patient> patientsFound = retrieveDicomConnectorResults(connector, seriesInstanceUids,
				SearchCriteriaType.SERIE_INSTANCE_UID);

		// Update manifest with patients found
		manifest.update(patientsFound, connector);
	}

	private void buildFromSopInstanceUidsDbConnector(Manifest manifest, List<String> sopInstanceUids,
			ConnectorProperty connector) {
		Set<Patient> patientsFound = retrieveDbConnectorResults(connector, QueryConstant.PARAM_SOP_INSTANCE_UIDS,
				sopInstanceUids, connector.getDbConnector().getQuery().getSopInstanceUidColumn(),
				QueryConstant.IN_SOP_INSTANCE_UID);

		// Update manifest with patients found
		manifest.update(patientsFound, connector);
	}

	private void buildFromSopInstanceUidsDicomConnector(Manifest manifest, List<String> sopInstanceUids,
			ConnectorProperty connector) {
		Set<Patient> patientsFound = retrieveDicomConnectorResults(connector, sopInstanceUids,
				SearchCriteriaType.SOP_INSTANCE_UID);

		// Update manifest with patients found
		manifest.update(patientsFound, connector);
	}

	private Set<Patient> retrieveDbConnectorResults(ConnectorProperty connector, String paramName,
			List<String> searchValues, String searchColumnName, String inParamName) {
		// Route to the connector db
		currentTenant.setCurrentTenant(connector.getId());

		// Request connector db with requested parameters
		SqlParameterSource parameters = new MapSqlParameterSource(paramName, searchValues);

		List<DbConnectorResult> dbConnectorResults = namedParameterJdbcTemplate.query(
				new StringBuilder().append(connector.getDbConnector().getQuery().getSelect()).append(QueryConstant.AND)
						.append(searchColumnName).append(inParamName).toString(),
				parameters, new BeanPropertyRowMapper<>(DbConnectorResult.class));

		// Route to weasis-manager default db
		currentTenant.clear();

		return transformDBConnectorResultsToPatients(dbConnectorResults);
	}

	private Set<Patient> transformDBConnectorResultsToPatients(List<DbConnectorResult> dbConnectorResults) {
		// TODO: mapstruct? possible?

		Set<Patient> patients = new HashSet<>();

		if (dbConnectorResults != null) {
			// Patients
			patients = dbConnectorResults.stream().map(rs -> new Patient(rs.getPatientId(), rs.getPatientName(),
					rs.getPatientBirthDate(), DicomPatientSex.valueOf(rs.getPatientSex()))).collect(Collectors.toSet());

			// Studies
			patients.forEach(patient -> patient.setStudies(dbConnectorResults.stream()
					.filter(rs -> Objects.equals(rs.getPatientId(), patient.getPatientID()))
					.map(rsp -> new Study(rsp.getStudyInstanceUid(), rsp.getStudyDescription(), rsp.getStudyDate(),
							rsp.getAccessionNumber(), rsp.getStudyId(), rsp.getReferringPhysicianName()))
					.collect(Collectors.toSet())));

			// Series
			patients.forEach(patient -> patient.getStudies()
					.forEach(study -> study.setSeries(dbConnectorResults.stream()
							.filter(rs -> Objects.equals(rs.getStudyInstanceUid(), study.getStudyInstanceUID()))
							.map(rss -> new Serie(rss.getSeriesInstanceUid(), rss.getSeriesDescription(),
									rss.getSeriesNumber(), rss.getModality()))
							.collect(Collectors.toSet()))));

			// Instance
			patients.forEach(patient -> patient.getStudies()
					.forEach(study -> study.getSeries().forEach(serie -> serie.setInstances(dbConnectorResults.stream()
							.filter(rs -> Objects.equals(rs.getSeriesInstanceUid(), serie.getSeriesInstanceUID()))
							.map(rss -> new Instance(rss.getSopInstanceUid(), rss.getInstanceNumber()))
							.collect(Collectors.toSet())))));
		}

		return patients;
	}

	private Set<Patient> retrieveDicomConnectorResults(ConnectorProperty connector, List<String> searchValues,
			SearchCriteriaType searchCriteriaType) {
		Set<Patient> patientsFound = new HashSet<>();
		if (Objects.equals(SearchCriteriaType.ACCESSION_NUMBER, searchCriteriaType)) {
			patientsFound = retrieveDicomConnectorResultsFromAccessionNumbers(connector, searchValues);
		}
		else if (Objects.equals(SearchCriteriaType.PATIENT_ID, searchCriteriaType)) {
			patientsFound = retrieveDicomConnectorResultsFromPatientIds(connector, searchValues);
		}
		else if (Objects.equals(SearchCriteriaType.STUDY_INSTANCE_UID, searchCriteriaType)) {
			patientsFound = retrieveDicomConnectorResultsFromStudyInstanceUids(connector, searchValues);
		}
		else if (Objects.equals(SearchCriteriaType.SERIE_INSTANCE_UID, searchCriteriaType)) {
			patientsFound = retrieveDicomConnectorResultsFromSerieInstanceUids(connector, searchValues);
		}
		else if (Objects.equals(SearchCriteriaType.SOP_INSTANCE_UID, searchCriteriaType)) {
			patientsFound = retrieveDicomConnectorResultsFromSopInstanceUids(connector, searchValues);
		}
		return patientsFound;
	}

	private Set<Patient> retrieveDicomConnectorResultsFromAccessionNumbers(ConnectorProperty connector,
			List<String> accessionNumbers) {
		Set<Patient> patients = new HashSet<>();
		accessionNumbers.stream()
				// Retrieve studies and patient
				.map(accessionNumber -> retrieveDicomPatientWithStudiesFromAccessionNumber(accessionNumber, connector))
				// Retrieve series and sop instances
				.forEach(patient -> retrieveDicomSeriesSopInstancesAndUpdatePatients(connector, patients, patient));
		return patients;
	}

	private Set<Patient> retrieveDicomConnectorResultsFromPatientIds(ConnectorProperty connector,
			List<String> patientIds) {
		Set<Patient> patients = new HashSet<>();
		patientIds.stream()
				// Retrieve studies and patient
				.map(patientId -> retrieveDicomPatientStudiesFromPatientId(patientId, connector))
				// Retrieve series and sop instances
				.forEach(patient -> retrieveDicomSeriesSopInstancesAndUpdatePatients(connector, patients, patient));
		return patients;
	}

	private Set<Patient> retrieveDicomConnectorResultsFromStudyInstanceUids(ConnectorProperty connector,
			List<String> studyInstanceUids) {
		Set<Patient> patients = new HashSet<>();
		studyInstanceUids.stream()
				// Retrieve studies and patient
				.map(studyInstanceUid -> retrieveDicomPatientStudiesFromStudyInstanceUid(studyInstanceUid, connector))
				// Retrieve series and sop instances
				.forEach(patient -> retrieveDicomSeriesSopInstancesAndUpdatePatients(connector, patients, patient));
		return patients;
	}

	private Set<Patient> retrieveDicomConnectorResultsFromSerieInstanceUids(ConnectorProperty connector,
			List<String> serieInstanceUids) {
		Set<Patient> patients = new HashSet<>();
		serieInstanceUids.stream()
				// Retrieve serie, study and patient
				.map(serieInstanceUid -> retrieveDicomPatientStudySerieFromSerieInstanceUid(serieInstanceUid,
						connector))
				// Retrieve sop instances
				.forEach(patient -> retrieveDicomSopInstancesAndUpdatePatients(connector, patients, patient));
		return patients;
	}

	private Set<Patient> retrieveDicomConnectorResultsFromSopInstanceUids(ConnectorProperty connector,
			List<String> sopInstanceUids) {
		Set<Patient> patients = new HashSet<>();
		sopInstanceUids.stream()
				// Retrieve serie, study and patient
				.map(sopInstanceUid -> retrieveDicomPatientStudySerieSopInstanceUidFromSopInstanceUid(sopInstanceUid,
						connector))
				// Merge in existing patient or add in list of patients
				.forEach(patient -> mergeOrAddInPatients(patients, patient));
		return patients;
	}

	private void retrieveDicomSopInstancesAndUpdatePatients(ConnectorProperty connector, Set<Patient> patients,
			Patient patient) {
		// Retrieve sop instances
		retrieveDicomSopInstancesFromStudySerieInstanceUids(patient, connector);

		// Merge in existing patient or add in list of patients
		mergeOrAddInPatients(patients, patient);
	}

	private void retrieveDicomSeriesSopInstancesAndUpdatePatients(ConnectorProperty connector, Set<Patient> patients,
			Patient patient) {
		// Retrieve series
		retrieveDicomSeriesFromStudyInstanceUid(patient, connector);

		// Retrieve sop instances
		retrieveDicomSopInstancesFromStudySerieInstanceUids(patient, connector);

		// Merge in existing patient or add in list of patients
		mergeOrAddInPatients(patients, patient);
	}

	private static void mergeOrAddInPatients(Set<Patient> patients, Patient patient) {
		// Merge in existing patient or add in list of patients
		Optional<Patient> optionalPatient = patients.stream()
				.filter(p -> Objects.equals(p.getPatientID(), patient.getPatientID())).findFirst();
		if (optionalPatient.isPresent()) {
			optionalPatient.get().merge(patient);
		}
		else {
			patients.add(patient);
		}
	}

	private List<Attributes> retrieveDicomQueryResults(ConnectorProperty connector,
			QueryRetrieveLevel queryRetrieveLevel, List<DicomParam> dicomParams) {
		DicomState state = CFind.process(connector.getDicomConnector().retrieveAdvancedParamsFromProperties(),
				new DicomNode(connector.getDicomConnector().getAet()),
				connector.getDicomConnector().retrieveDicomNodeFromProperties(), 0, queryRetrieveLevel,
				dicomParams.toArray(new DicomParam[] {}));

		// Retrieve query results from dicom
		return state.getDicomRSP();
	}

	private Patient retrieveDicomPatientStudySerieFromSerieInstanceUid(String serieInstanceUid,
			ConnectorProperty connector) {
		// TODO: ask in pacs connector buildFromSeriesInstanceUID: QueryOption.RELATIONAL
		// ?
		// Define query to retrieve patient,studies, serie from serie instance uid and
		// process dicom query
		List<Attributes> patientStudySerieAttributes = retrieveDicomQueryResults(connector, QueryRetrieveLevel.SERIES,
				definePatientStudySerieDicomParamsFromSerieInstanceUid(serieInstanceUid));

		return createPatientFromPatientStudySerieAttributes(patientStudySerieAttributes, connector);
	}

	private Patient retrieveDicomPatientWithStudiesFromAccessionNumber(String accessionNumber,
			ConnectorProperty connector) {
		// Define query to retrieve patient,studies from accession number and process
		// dicom query
		List<Attributes> patientStudiesAttributes = retrieveDicomQueryResults(connector, QueryRetrieveLevel.STUDY,
				definePatientStudiesDicomParamsFromAccessionNumber(accessionNumber));

		return createPatientFromPatientStudiesAttributes(patientStudiesAttributes);
	}

	private Patient retrieveDicomPatientStudiesFromPatientId(String patientId, ConnectorProperty connector) {
		// TODO: demander Nicolas, dans pacs-connector gestion des ^^^ buildFromPatientID:
		// à reprendre?
		// Define query to retrieve patient, studies from patient id and process dicom
		// query
		List<Attributes> patientStudiesAttributes = retrieveDicomQueryResults(connector, QueryRetrieveLevel.STUDY,
				definePatientStudiesDicomParamsFromPatientId(patientId));

		return createPatientFromPatientStudiesAttributes(patientStudiesAttributes);
	}

	private Patient retrieveDicomPatientStudiesFromStudyInstanceUid(String studyInstanceUid,
			ConnectorProperty connector) {
		// Define query to retrieve patient,studies from study instance uid and process
		// dicom query
		List<Attributes> patientStudiesAttributes = retrieveDicomQueryResults(connector, QueryRetrieveLevel.STUDY,
				definePatientStudiesDicomParamsFromStudyInstanceUid(studyInstanceUid));

		return createPatientFromPatientStudiesAttributes(patientStudiesAttributes);
	}

	private Patient retrieveDicomPatientStudySerieSopInstanceUidFromSopInstanceUid(String sopInstanceUid,
			ConnectorProperty connector) {
		// TODO: ask in pacs connector buildFromSopInstanceUID: QueryOption.RELATIONAL ?
		// Define query to retrieve patient,studies, serie, instance from sop instance uid
		// and
		// process dicom query
		List<Attributes> patientStudySerieSopInstanceAttributes = retrieveDicomQueryResults(connector,
				QueryRetrieveLevel.IMAGE,
				definePatientStudySerieSopInstanceDicomParamsFromSopInstanceUid(sopInstanceUid));

		return createPatientFromPatientStudySerieSopInstanceAttributes(patientStudySerieSopInstanceAttributes,
				connector);

	}

	private static Patient createPatientFromPatientStudiesAttributes(List<Attributes> patientStudiesAttributes) {
		Patient patient = null;

		// Retrieve studies
		Set<Study> studies = patientStudiesAttributes.stream()
				.map(studyFound -> new Study(studyFound.getString(Tag.StudyInstanceUID),
						studyFound.getString(Tag.StudyDescription),
						DateTimeUtil.toLocalDate(studyFound.getDate(Tag.StudyDate)),
						DateTimeUtil.toLocalTime(studyFound.getDate(Tag.StudyTime)),
						studyFound.getString(Tag.AccessionNumber), studyFound.getString(Tag.StudyID),
						studyFound.getString(Tag.ReferringPhysicianName)))
				.collect(Collectors.toSet());

		Optional<Attributes> optionalPatient = patientStudiesAttributes.stream().findFirst();
		if (optionalPatient.isPresent()) {
			Attributes attributesPatient = optionalPatient.get();
			// Build patient
			patient = buildPatientFromAttributes(attributesPatient);
			// Set studies found
			patient.setStudies(studies);
		}
		return patient;
	}

	private static Patient buildPatientFromAttributes(Attributes attributesPatient) {
		return new Patient(attributesPatient.getString(Tag.PatientID), attributesPatient.getString(Tag.PatientName),
				attributesPatient.getString(Tag.IssuerOfPatientID),
				DateTimeUtil.toLocalDate(attributesPatient.getDate(Tag.PatientBirthDate)),
				DateTimeUtil.toLocalTime(attributesPatient.getDate(Tag.PatientBirthTime)),
				DicomPatientSex.valueOf(attributesPatient.getString(Tag.PatientSex)));
	}

	private Patient createPatientFromPatientStudySerieSopInstanceAttributes(
			List<Attributes> patientStudySerieSopInstanceAttributes, ConnectorProperty connector) {
		Patient patient = null;
		// Retrieve attribute
		Optional<Attributes> optionalPatientStudySerieSopInstanceAttributes = patientStudySerieSopInstanceAttributes
				.stream().findFirst();

		if (optionalPatientStudySerieSopInstanceAttributes.isPresent()) {
			Attributes patientStudySerieSopInstanceAttribute = optionalPatientStudySerieSopInstanceAttributes.get();
			// Instance
			Instance instance = buildSopInstanceFromAttribute(patientStudySerieSopInstanceAttribute);
			// Serie
			Serie serie = buildSerieFromAttribute(connector, patientStudySerieSopInstanceAttribute);
			// Study
			Study study = buildStudyFromAttribute(patientStudySerieSopInstanceAttribute);
			// Patient
			patient = buildPatientFromAttributes(patientStudySerieSopInstanceAttribute);
			// Add in lists
			serie.getInstances().add(instance);
			study.getSeries().add(serie);
			patient.getStudies().add(study);
		}

		return patient;
	}

	private Patient createPatientFromPatientStudySerieAttributes(List<Attributes> patientStudySerieAttributes,
			ConnectorProperty connector) {
		Patient patient = null;
		// Retrieve serie
		Optional<Attributes> optionalPatientStudySerieAttributes = patientStudySerieAttributes.stream().findFirst();

		if (optionalPatientStudySerieAttributes.isPresent()) {
			Attributes patientStudySerieAttribute = optionalPatientStudySerieAttributes.get();
			// Serie
			Serie serie = buildSerieFromAttribute(connector, patientStudySerieAttribute);
			// Study
			Study study = buildStudyFromAttribute(patientStudySerieAttribute);
			// Patient
			patient = buildPatientFromAttributes(patientStudySerieAttribute);
			// Add in lists
			study.getSeries().add(serie);
			patient.getStudies().add(study);
		}

		return patient;
	}

	private Instance buildSopInstanceFromAttribute(Attributes patientStudySerieSopInstanceAttribute) {
		return new Instance(patientStudySerieSopInstanceAttribute.getString(Tag.SOPInstanceUID),
				Integer.parseInt(patientStudySerieSopInstanceAttribute.getString(Tag.InstanceNumber)));
	}

	private static Serie buildSerieFromAttribute(ConnectorProperty connector, Attributes patientStudySerieAttribute) {
		return new Serie(patientStudySerieAttribute.getString(Tag.SeriesInstanceUID),
				patientStudySerieAttribute.getString(Tag.SeriesDescription),
				Integer.parseInt(patientStudySerieAttribute.getString(Tag.SeriesNumber)),
				patientStudySerieAttribute.getString(Tag.Modality),
				connector.getDicomConnector().getWado().getTransferSyntaxUid(),
				connector.getDicomConnector().getWado().getCompressionRate());
	}

	private static Study buildStudyFromAttribute(Attributes patientStudySerieAttribute) {
		return new Study(patientStudySerieAttribute.getString(Tag.StudyInstanceUID),
				patientStudySerieAttribute.getString(Tag.StudyDescription),
				DateTimeUtil.toLocalDate(patientStudySerieAttribute.getDate(Tag.StudyDate)),
				DateTimeUtil.toLocalTime(patientStudySerieAttribute.getDate(Tag.StudyTime)),
				patientStudySerieAttribute.getString(Tag.AccessionNumber),
				patientStudySerieAttribute.getString(Tag.StudyID),
				patientStudySerieAttribute.getString(Tag.ReferringPhysicianName));
	}

	private void retrieveDicomSeriesFromStudyInstanceUid(Patient patient, ConnectorProperty connector) {
		patient.getStudies().forEach(study -> {
			// Define and process dicom query to retrieve series from study instance uid
			List<Attributes> seriesAttributes = retrieveDicomQueryResults(connector, QueryRetrieveLevel.SERIES,
					defineSeriesDicomParamsFromStudyInstanceUid(study.getStudyInstanceUID()));
			// Retrieve series from attributes and update study
			study.setSeries(seriesAttributes.stream()
					.map(s -> new Serie(s.getString(Tag.SeriesInstanceUID), s.getString(Tag.SeriesDescription),
							Integer.parseInt(s.getString(Tag.SeriesNumber)), s.getString(Tag.Modality),
							connector.getDicomConnector().getWado().getTransferSyntaxUid(),
							connector.getDicomConnector().getWado().getCompressionRate()))
					.collect(Collectors.toSet()));
		});
	}

	private void retrieveDicomSopInstancesFromStudySerieInstanceUids(Patient patient, ConnectorProperty connector) {
		patient.getStudies().forEach(study -> study.getSeries().forEach(serie -> {
			// Define and process dicom query to retrieve sop instances from serie
			// instance uid and study instance uid
			List<Attributes> sopInstancesAttributes = retrieveDicomQueryResults(connector, QueryRetrieveLevel.IMAGE,
					defineSopInstanceDicomParamsFromStudySerieInstanceUids(study.getStudyInstanceUID(),
							serie.getSeriesInstanceUID()));

			// Retrieve instances from attributes and update serie
			serie.setInstances(sopInstancesAttributes.stream().map(s -> new Instance(s.getString(Tag.SOPInstanceUID),
					Integer.parseInt(s.getString(Tag.InstanceNumber)))).collect(Collectors.toSet()));
		}));
	}

	private List<DicomParam> defineSopInstanceDicomParamsFromStudySerieInstanceUids(String studyInstanceUID,
			String seriesInstanceUID) {
		return Arrays.asList(
				// Matching Keys
				new DicomParam(Tag.StudyInstanceUID, studyInstanceUID),
				new DicomParam(Tag.SeriesInstanceUID, seriesInstanceUID),
				// Return Keys
				CFind.SOPInstanceUID, CFind.InstanceNumber);
	}

	private List<DicomParam> definePatientStudiesDicomParamsFromAccessionNumber(String accessionNumber) {
		return Arrays.asList(
				// Matching Keys
				new DicomParam(Tag.AccessionNumber, accessionNumber),
				// Return Keys
				CFind.PatientID, CFind.IssuerOfPatientID, CFind.PatientName, CFind.PatientBirthDate, CFind.PatientSex,
				CFind.ReferringPhysicianName, CFind.StudyDescription, CFind.StudyDate, CFind.StudyTime,
				CFind.StudyInstanceUID, CFind.StudyID);
	}

	private List<DicomParam> defineSeriesDicomParamsFromStudyInstanceUid(String studyInstanceUid) {
		return Arrays.asList(
				// Matching Keys
				new DicomParam(Tag.StudyInstanceUID, studyInstanceUid),
				// Return Keys
				CFind.SeriesInstanceUID, CFind.Modality, CFind.SeriesNumber, CFind.SeriesDescription);
	}

	private List<DicomParam> definePatientStudiesDicomParamsFromPatientId(String patientId) {
		return Arrays.asList(
				// Matching Keys
				new DicomParam(Tag.PatientID, patientId),
				// Return Keys
				CFind.PatientID, CFind.IssuerOfPatientID, CFind.PatientName, CFind.PatientBirthDate, CFind.PatientSex,
				CFind.ReferringPhysicianName, CFind.StudyDescription, CFind.StudyDate, CFind.StudyTime,
				CFind.StudyInstanceUID, CFind.StudyID);
	}

	private List<DicomParam> definePatientStudiesDicomParamsFromStudyInstanceUid(String studyInstanceUid) {
		return Arrays.asList(
				// Matching Keys
				new DicomParam(Tag.StudyInstanceUID, studyInstanceUid),
				// Return Keys
				CFind.PatientID, CFind.IssuerOfPatientID, CFind.PatientName, CFind.PatientBirthDate, CFind.PatientSex,
				CFind.ReferringPhysicianName, CFind.StudyDescription, CFind.StudyDate, CFind.StudyTime,
				CFind.StudyInstanceUID, CFind.StudyID);
	}

	private List<DicomParam> definePatientStudySerieDicomParamsFromSerieInstanceUid(String serieInstanceUid) {
		return Arrays.asList(
				// Matching Keys
				new DicomParam(Tag.SeriesInstanceUID, serieInstanceUid),
				// Return Keys
				CFind.PatientID, CFind.IssuerOfPatientID, CFind.PatientName, CFind.PatientBirthDate, CFind.PatientSex,
				CFind.ReferringPhysicianName, CFind.StudyDescription, CFind.StudyDate, CFind.StudyTime,
				CFind.AccessionNumber, CFind.StudyInstanceUID, CFind.StudyID, CFind.Modality, CFind.SeriesNumber,
				CFind.SeriesDescription);
	}

	private List<DicomParam> definePatientStudySerieSopInstanceDicomParamsFromSopInstanceUid(String sopInstanceUid) {
		return Arrays.asList(
				// Matching Keys
				new DicomParam(Tag.SOPInstanceUID, sopInstanceUid),
				// Return Keys
				CFind.PatientID, CFind.IssuerOfPatientID, CFind.PatientName, CFind.PatientBirthDate, CFind.PatientSex,
				CFind.ReferringPhysicianName, CFind.StudyDescription, CFind.StudyDate, CFind.StudyTime,
				CFind.AccessionNumber, CFind.StudyInstanceUID, CFind.StudyID, CFind.Modality, CFind.SeriesNumber,
				CFind.SeriesDescription, CFind.InstanceNumber);
	}

}
