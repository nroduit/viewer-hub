package org.weasis.manager.back.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.DisplayService;
import org.weasis.manager.back.service.ManifestService;

@Service
public class DisplayServiceImpl implements DisplayService {

	// Services
	private final CacheService cacheService;

	private final ManifestService manifestService;

	@Value("${weasis-manager.server.url}")
	private String weasisManagerServerUrl;

	@Autowired
	public DisplayServiceImpl(final CacheService cacheService, final ManifestService manifestService) {
		this.cacheService = cacheService;
		this.manifestService = manifestService;
	}

	@Override
	public String retrieveWeasisLaunchUrl(SearchCriteria searchCriteria) {
		// Hash parameters to build the key
		String key = cacheService.constructKeyDependingOnSearchParameters(searchCriteria);

		// Check if key exists in the redis cache
		if (cacheService.get(key) == null) {
			// If not existing build the manifest asynchronously
			manifestService.buildManifest(key, searchCriteria);
		}

		return buildWeasisLaunchUrl(key);
	}

	private String buildWeasisLaunchUrl(String id) {
		// TODO: mettre les autres parametres ?..cf pacs connector invokeWeasis
		return "weasis://$dicom:get -w \"%s%s?id=%s\"".formatted(weasisManagerServerUrl,
				EndPoint.MANIFEST_PATH, id);
	}

}
