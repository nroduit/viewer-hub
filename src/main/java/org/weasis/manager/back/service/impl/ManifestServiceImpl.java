package org.weasis.manager.back.service.impl;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.enums.IHERequestType;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.WeasisIHESearchCriteria;
import org.weasis.manager.back.model.WeasisSearchCriteria;
import org.weasis.manager.back.model.manifest.HttpTag;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.ConnectorQueryService;
import org.weasis.manager.back.service.ManifestService;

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
		boolean isRequestAuthenticated = authentication != null;
		Manifest manifest = searchCriteria instanceof WeasisIHESearchCriteria
				? buildManifestWithIHESearchCriteria((WeasisIHESearchCriteria) searchCriteria, isRequestAuthenticated)
				: buildManifestWithoutIHESearchCriteria((WeasisSearchCriteria) searchCriteria, isRequestAuthenticated);

		// Add token for arc queries which don't use wado login/password
		addAuthenticationTokenInManifestHttpTags(authentication, manifest);

		// Set the manifest in the cache
		cacheService.putManifest(key, manifest);
		log.info("Manifest built for key:" + key + " and search criteria:" + searchCriteria);
	}

	@Override
	public Manifest retrieveManifest(String key) {
		log.info("Manifest with key:" + key + " has been retrieved");
		return cacheService.getManifest(key);
	}

	/**
	 * Build manifest with weasis search criteria
	 *
	 * @param searchCriteria         Search criteria
	 * @param isRequestAuthenticated
	 * @return Manifest built
	 */
	private Manifest buildManifestWithoutIHESearchCriteria(WeasisSearchCriteria searchCriteria, boolean isRequestAuthenticated) {
		log.debug("Building manifest without IHE search criteria");
		Manifest manifest = new Manifest(isRequestAuthenticated);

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
	 * Add token authentication to arc queries only for authenticated requests
	 * @param authentication Authentication to evaluate
	 * @param manifest Manifest to update
	 */
	private static void addAuthenticationTokenInManifestHttpTags(Authentication authentication, Manifest manifest) {
		// If request is authenticated
		if (authentication != null) {
			manifest.getArcQueries()
				.forEach(arcQuery -> arcQuery.getHttpTags()
					.add(new HttpTag(HttpHeaders.AUTHORIZATION, "%s %s".formatted(
							OAuth2AccessToken.TokenType.BEARER.getValue(),
							((DefaultOidcUser) (authentication.getPrincipal())).getIdToken().getTokenValue()))));
		}
	}

	/**
	 * Build manifest with IHE search criteria
	 *
	 * @param searchCriteria Search criteria
	 * @param isRequestAuthenticated Flag to know if the request is authenticated
	 * @return Manifest built
	 */
	private Manifest buildManifestWithIHESearchCriteria(WeasisIHESearchCriteria searchCriteria, boolean isRequestAuthenticated) {
		log.debug("Building manifest with IHE search criteria");

		// TODO: addGeneralViewerMessage...
		// TODO: decrypt..
		// TODO: doBuildQuery...

		Manifest manifest = new Manifest(isRequestAuthenticated);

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
