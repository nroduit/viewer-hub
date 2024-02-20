package org.weasis.manager.back.service.impl;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.enums.IHERequestType;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.WeasisIHESearchCriteria;
import org.weasis.manager.back.model.WeasisSearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.ConnectorQueryService;
import org.weasis.manager.back.service.ManifestService;
import org.weasis.manager.back.util.DateTimeUtil;

import java.util.Set;

/**
 * Service managing manifest
 */
@Service
@Slf4j
public class ManifestServiceImpl implements ManifestService {

	// Services
	private final CacheService cacheService;

	private final ConnectorQueryService connectorQueryService;

	/**
	 * Autowired constructor
	 * @param cacheService Cache service
	 * @param connectorQueryService Connector query service
	 */
	@Autowired
	public ManifestServiceImpl(final CacheService cacheService, final ConnectorQueryService connectorQueryService) {
		this.cacheService = cacheService;
		this.connectorQueryService = connectorQueryService;
	}

	@Override
	@Async
	public void buildManifest(String key, @Valid SearchCriteria searchCriteria, Authentication authentication) {
		// Build the manifest depending on the configured connectors
		Manifest manifest = searchCriteria instanceof WeasisIHESearchCriteria
				? buildManifestWithIHESearchCriteria((WeasisIHESearchCriteria) searchCriteria, authentication, key)
				: buildManifestWithoutIHESearchCriteria((WeasisSearchCriteria) searchCriteria, authentication, key);

		// Update the build duration
		manifest.setBuildDuration(DateTimeUtil.retrieveDurationFromDateTimeInMs(manifest.getStartManifestRequest()));

		// Construction of the manifest is over: set the manifest in the cache
		manifest.setBuildInProgress(false);
		cacheService.putManifest(key, manifest);
		log.info("Manifest built for key:" + key + " and search criteria:" + searchCriteria);
	}

	@Override
	public Manifest retrieveManifest(String key) {
		return cacheService.getManifest(key);
	}

	/**
	 * Build manifest with weasis search criteria
	 * @param searchCriteria Search criteria
	 * @param authentication Authentication: used to know depending on the connector if
	 * basic or oAuth2 wado parameters should be used
	 * @return Manifest built
	 */
	private Manifest buildManifestWithoutIHESearchCriteria(WeasisSearchCriteria searchCriteria,
			Authentication authentication, String key) {
		log.debug("Building manifest without IHE search criteria");
		Manifest manifest = new Manifest(authentication, searchCriteria);

		// Set flag manifest under construction and set it in the cache
		manifest.setBuildInProgress(true);
		cacheService.putManifestIfAbsent(key, manifest);

		// TODO: addGeneralViewerMessage...
		// TODO: decrypt..
		// TODO: doBuildQuery...

		// Sop Instance Uid
		if (!searchCriteria.getObjectUID().isEmpty()) {
			connectorQueryService.buildFromSopInstanceUids(manifest, searchCriteria.getObjectUID(),
					searchCriteria.getArchive());
		}
		// Series Instance Uid
		if (!searchCriteria.getSeriesUID().isEmpty()) {
			connectorQueryService.buildFromSeriesInstanceUids(manifest, searchCriteria.getSeriesUID(),
					searchCriteria.getArchive());
		}
		// Accession Number
		if (!searchCriteria.getAccessionNumber().isEmpty()) {
			connectorQueryService.buildFromStudyAccessionNumbers(manifest, searchCriteria.getAccessionNumber(),
					searchCriteria.getArchive());
		}
		// Study Uid
		if (!searchCriteria.getStudyUID().isEmpty()) {
			connectorQueryService.buildFromStudyInstanceUids(manifest, searchCriteria.getStudyUID(),
					searchCriteria.getArchive());
		}
		// Patient Id
		if (!searchCriteria.getPatientID().isEmpty()) {
			connectorQueryService.buildFromPatientIds(manifest, searchCriteria.getPatientID(), searchCriteria);
		}

		// manifest built
		return manifest;
	}

	/**
	 * Build manifest with IHE search criteria
	 * @param searchCriteria Search criteria
	 * @param authentication Authentication: used to know depending on the connector if
	 * basic or oAuth2 wado parameters should be used
	 * @return Manifest built
	 */
	private Manifest buildManifestWithIHESearchCriteria(WeasisIHESearchCriteria searchCriteria,
			Authentication authentication, String key) {
		log.debug("Building manifest with IHE search criteria");

		// TODO: addGeneralViewerMessage...
		// TODO: decrypt..
		// TODO: doBuildQuery...

		Manifest manifest = new Manifest(authentication, searchCriteria);

		// Set flag manifest under construction and set it in the cache
		manifest.setBuildInProgress(true);
		cacheService.putManifestIfAbsent(key, manifest);

		// Study level
		if (searchCriteria.getRequestType() == IHERequestType.STUDY) {
			if (!searchCriteria.getAccessionNumber().isEmpty()) {
				connectorQueryService.buildFromStudyAccessionNumbers(manifest, searchCriteria.getAccessionNumber(),
						searchCriteria.getArchive());
			}
			else if (!searchCriteria.getStudyUID().isEmpty()) {
				connectorQueryService.buildFromStudyInstanceUids(manifest, searchCriteria.getStudyUID(),
						searchCriteria.getArchive());
			}
		}
		// Patient level
		else if (searchCriteria.getRequestType() == IHERequestType.PATIENT) {
			connectorQueryService.buildFromPatientIds(manifest, Set.of(searchCriteria.getPatientID()), searchCriteria);
		}

		// Manifest built
		return manifest;
	}

}
