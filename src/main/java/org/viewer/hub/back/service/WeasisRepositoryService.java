package org.viewer.hub.back.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.viewer.hub.back.model.asset.WeasisAssetModel;
import org.viewer.hub.front.views.bundle.repository.component.WeasisAssetFilter;

/**
 * Service managing the Weasis Nexus Repository
 */
public interface WeasisRepositoryService {

	/**
	 * Retrieve the Weasis assets from the Nexus repository corresponding to the package
	 * to deploy: the different versions of weasis-native.zip built
	 * @param filter Filter to evaluate
	 * @param pageable Pageable to evaluate
	 * @return List of assets found
	 */
	Page<WeasisAssetModel> retrieveWeasisAssets(WeasisAssetFilter filter, Pageable pageable);

	int countWeasisAssets(WeasisAssetFilter filter);

}
