package org.weasis.manager.back.service.impl;

import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.enums.IHERequestType;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.WeasisIHESearchCriteria;
import org.weasis.manager.back.model.WeasisSearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.ConnectorQueryService;
import org.weasis.manager.back.service.ManifestService;

@Service
@Slf4j
public class ManifestServiceImpl implements ManifestService {

	private final CacheService cacheService;

	private final ConnectorQueryService connectorQueryService;

	@Autowired
	public ManifestServiceImpl(final CacheService cacheService, final ConnectorQueryService connectorQueryService) {
		this.cacheService = cacheService;
		this.connectorQueryService = connectorQueryService;
	}

	@Override
	@Async
	public void buildManifest(String key, SearchCriteria searchCriteria) {
		// Build the manifest depending on the configured connectors
		Manifest manifest = searchCriteria instanceof WeasisIHESearchCriteria
				? buildManifestWithIHESearchCriteria((WeasisIHESearchCriteria) searchCriteria)
				: buildManifestWithoutIHESearchCriteria((WeasisSearchCriteria) searchCriteria);

		// Set the manifest in the cache
		cacheService.put(key, manifest);
	}

	@Override
	public Manifest retrieveManifest(String key) {
		return cacheService.get(key);
	}

	private Manifest buildManifestWithoutIHESearchCriteria(WeasisSearchCriteria searchCriteria) {
		log.debug("Building manifest without IHE search criteria");

		Manifest manifest = new Manifest();

		// TODO: isRequestIDAllowed...
		// TODO: decrypt..
		// TODO: doBuildQuery...
		// TODO: addGeneralViewerMessage...

		// Sop Instance Uid
		if (!searchCriteria.getObjectUID().isEmpty()) {
			connectorQueryService.buildFromSopInstanceUids(manifest, searchCriteria.getObjectUID(), searchCriteria.getArchive());
		}
		// Series Instance Uid
		if (!searchCriteria.getSeriesUID().isEmpty()) {
			connectorQueryService.buildFromSeriesInstanceUids(manifest, searchCriteria.getSeriesUID(), searchCriteria.getArchive());
		}
		// Accession Number
		if (!searchCriteria.getAccessionNumber().isEmpty()) {
			connectorQueryService.buildFromStudyAccessionNumbers(manifest, searchCriteria.getAccessionNumber(), searchCriteria.getArchive());
		}
		// Study Uid
		if (!searchCriteria.getStudyUID().isEmpty()) {
			connectorQueryService.buildFromStudyInstanceUids(manifest, searchCriteria.getStudyUID(), searchCriteria.getArchive());
		}
		// Patient Id
		if (!searchCriteria.getPatientID().isEmpty()) {
			connectorQueryService.buildFromPatientIds(manifest, searchCriteria.getPatientID(), searchCriteria.getArchive());
		}

		// TODO: populate other values in manifest...

		return manifest;
	}

	private Manifest buildManifestWithIHESearchCriteria(WeasisIHESearchCriteria searchCriteria) {
		log.debug("Building manifest with IHE search criteria");

		// TODO: isRequestIDAllowed...
		// TODO: decrypt..
		// TODO: doBuildQuery...
		// TODO: addGeneralViewerMessage...

		Manifest manifest = new Manifest();

		if (searchCriteria.getRequestType() == IHERequestType.STUDY) {
			if (!searchCriteria.getAccessionNumber().isEmpty()) {
				connectorQueryService.buildFromStudyAccessionNumbers(manifest, searchCriteria.getAccessionNumber(), searchCriteria.getArchive());
			}
			else if (!searchCriteria.getStudyUID().isEmpty()) {
				connectorQueryService.buildFromStudyInstanceUids(manifest, searchCriteria.getStudyUID(),
						searchCriteria.getArchive());
			}
		}
		else if (searchCriteria.getRequestType() == IHERequestType.PATIENT) {
			connectorQueryService.buildFromPatientIds(manifest,
					Set.of(searchCriteria.getPatientID()), searchCriteria.getArchive());
		}

		// TODO: populate other values in manifest...

		return manifest;
	}

}
