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
import org.weasis.manager.back.config.properties.SearchCriteriaConfigurationProperties;
import org.weasis.manager.back.enums.IHERequestType;
import org.weasis.manager.back.enums.QueryLevelType;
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

	// Properties
	final SearchCriteriaConfigurationProperties searchCriteriaConfigurationProperties;

	// Services
	private final CacheService cacheService;

	private final ConnectorQueryService connectorQueryService;

	/**
	 * Autowired constructor
	 * @param cacheService Cache service
	 * @param connectorQueryService Connector query service
	 */
	@Autowired
	public ManifestServiceImpl(final CacheService cacheService, final ConnectorQueryService connectorQueryService,
			final SearchCriteriaConfigurationProperties searchCriteriaConfigurationProperties) {
		this.cacheService = cacheService;
		this.connectorQueryService = connectorQueryService;
		this.searchCriteriaConfigurationProperties = searchCriteriaConfigurationProperties;
	}

	@Override
	@Async
	public void buildManifest(String key, @Valid SearchCriteria searchCriteria, Authentication authentication) {
		// Build the manifest depending on the configured connectors
		Manifest manifest = searchCriteria instanceof WeasisIHESearchCriteria
				? buildManifestWithIHESearchCriteria((WeasisIHESearchCriteria) searchCriteria)
				: buildManifestWithoutIHESearchCriteria((WeasisSearchCriteria) searchCriteria);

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
	 * @param searchCriteria Search criteria
	 * @return Manifest built
	 */
	private Manifest buildManifestWithoutIHESearchCriteria(WeasisSearchCriteria searchCriteria) {
		log.debug("Building manifest without IHE search criteria");
		Manifest manifest = new Manifest();

		// TODO: addGeneralViewerMessage...
		// TODO: decrypt..
		// TODO: doBuildQuery...

		// Sop Instance Uid
		if (!searchCriteria.getObjectUID().isEmpty()
				&& !searchCriteriaConfigurationProperties.getDeactivated().contains(QueryLevelType.SOP_INSTANCE_UID)) {
			connectorQueryService.buildFromSopInstanceUids(manifest, searchCriteria.getObjectUID(),
					searchCriteria.getArchive());
		}
		// Series Instance Uid
		if (!searchCriteria.getSeriesUID().isEmpty() && !searchCriteriaConfigurationProperties.getDeactivated()
			.contains(QueryLevelType.SERIE_INSTANCE_UID)) {
			connectorQueryService.buildFromSeriesInstanceUids(manifest, searchCriteria.getSeriesUID(),
					searchCriteria.getArchive());
		}
		// Accession Number
		if (!searchCriteria.getAccessionNumber().isEmpty() && !searchCriteriaConfigurationProperties.getDeactivated()
			.contains(QueryLevelType.STUDY_ACCESSION_NUMBER)) {
			connectorQueryService.buildFromStudyAccessionNumbers(manifest, searchCriteria.getAccessionNumber(),
					searchCriteria.getArchive());
		}
		// Study Uid
		if (!searchCriteria.getStudyUID().isEmpty() && !searchCriteriaConfigurationProperties.getDeactivated()
			.contains(QueryLevelType.STUDY_INSTANCE_UID)) {
			connectorQueryService.buildFromStudyInstanceUids(manifest, searchCriteria.getStudyUID(),
					searchCriteria.getArchive());
		}
		// Patient Id
		if (!searchCriteria.getPatientID().isEmpty()
				&& !searchCriteriaConfigurationProperties.getDeactivated().contains(QueryLevelType.PATIENT_ID)) {
			connectorQueryService.buildFromPatientIds(manifest, searchCriteria.getPatientID(), searchCriteria);
		}

		// manifest built
		return manifest;
	}

	/**
	 * Add token authentication for arc queries which don't use wado login/password
	 * @param authentication Authentication
	 * @param manifest Manifest to update
	 */
	private static void addAuthenticationTokenInManifestHttpTags(Authentication authentication, Manifest manifest) {
		if (authentication != null) {
			manifest.getArcQueries()
				// Set only to arc queries which do not use wado login/password
				.stream()
				.filter(a -> a.getWebLogin() == null || a.getWebLogin().isBlank())
				.forEach(arcQuery -> arcQuery.getHttpTags()
					.add(new HttpTag(HttpHeaders.AUTHORIZATION, "%s %s".formatted(
							OAuth2AccessToken.TokenType.BEARER.getValue(),
							((DefaultOidcUser) (authentication.getPrincipal())).getIdToken().getTokenValue()))));
		}
	}

	/**
	 * Build manifest with IHE search criteria
	 * @param searchCriteria Search criteria
	 * @return Manifest built
	 */
	private Manifest buildManifestWithIHESearchCriteria(WeasisIHESearchCriteria searchCriteria) {
		log.debug("Building manifest with IHE search criteria");

		// TODO: addGeneralViewerMessage...
		// TODO: decrypt..
		// TODO: doBuildQuery...

		Manifest manifest = new Manifest();

		// Study level
		if (searchCriteria.getRequestType() == IHERequestType.STUDY) {
			if (!searchCriteria.getAccessionNumber().isEmpty()
					&& !searchCriteriaConfigurationProperties.getDeactivated()
						.contains(QueryLevelType.STUDY_ACCESSION_NUMBER)) {
				connectorQueryService.buildFromStudyAccessionNumbers(manifest, searchCriteria.getAccessionNumber(),
						searchCriteria.getArchive());
			}
			else if (!searchCriteria.getStudyUID().isEmpty() && !searchCriteriaConfigurationProperties.getDeactivated()
				.contains(QueryLevelType.STUDY_INSTANCE_UID)) {
				connectorQueryService.buildFromStudyInstanceUids(manifest, searchCriteria.getStudyUID(),
						searchCriteria.getArchive());
			}
		}
		// Patient level
		else if (searchCriteria.getRequestType() == IHERequestType.PATIENT
				&& !searchCriteriaConfigurationProperties.getDeactivated().contains(QueryLevelType.PATIENT_ID)) {
			connectorQueryService.buildFromPatientIds(manifest, Set.of(searchCriteria.getPatientID()), searchCriteria);
		}

		// Manifest built
		return manifest;
	}

}
