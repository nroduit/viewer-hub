package org.viewer.hub.back.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.viewer.hub.back.model.asset.SearchAssetsResponseModel;
import org.viewer.hub.back.model.asset.WeasisAssetModel;
import org.viewer.hub.back.service.PackageService;
import org.viewer.hub.back.service.WeasisRepositoryService;
import org.viewer.hub.back.util.PageUtil;
import org.viewer.hub.front.views.bundle.repository.component.WeasisAssetFilter;

import java.util.ArrayList;
import java.util.List;

/**
 * Service managing the Weasis Nexus Repository
 */
@Service
@Slf4j
public class WeasisRepositoryServiceImpl implements WeasisRepositoryService {

	// Name of the Weasis repository
	private final String weasisRepositoryName;

	// Path to access the different versions of Weasis in the repository
	private final String weasisRepositoryGroup;

	// WebClient to search for assets in the nexus repository
	private final WebClient webClientSearchAssetsRepository;

	// Services
	private final PackageService packageService;

	// http://localhost:8086/service/rest/v1/search/assets?repository=weasis&group=org.weasis.package&maven.extension=zip

	@Autowired
	public WeasisRepositoryServiceImpl(@Value("${weasis.repository.name}") String weasisRepositoryName,
			@Value("${weasis.repository.group}") String weasisRepositoryGroup,
			WebClient webClientSearchAssetsRepository, final PackageService packageService) {
		this.weasisRepositoryName = weasisRepositoryName;
		this.weasisRepositoryGroup = weasisRepositoryGroup;
		this.webClientSearchAssetsRepository = webClientSearchAssetsRepository;
		this.packageService = packageService;
	}

	@Override
	public Page<WeasisAssetModel> retrieveWeasisAssets(WeasisAssetFilter filter, Pageable pageable) {
		List<WeasisAssetModel> weasisAssetModels = retrieveWeasisAssets(filter);
		return weasisAssetModels != null && !weasisAssetModels.isEmpty()
				? PageUtil.convertToPage(weasisAssetModels, pageable) : Page.empty();
	}

	@Override
	public int countWeasisAssets(WeasisAssetFilter filter) {
		return retrieveWeasisAssets(filter).size();
	}

	private List<WeasisAssetModel> retrieveWeasisAssets(WeasisAssetFilter filters) {
		// Call repository api to retrieve the assets
		SearchAssetsResponseModel searchAssetsResponseModel = webClientSearchAssetsRepository.get()
			.uri(uriBuilder -> uriBuilder.queryParam("repository", weasisRepositoryName)
				.queryParam("group", weasisRepositoryGroup)
				.queryParam("maven.extension", "zip")
				.build())
			// .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
			.retrieve()
			.bodyToMono(SearchAssetsResponseModel.class)
			.block();

		// Transform to models
		List<WeasisAssetModel> weasisAssetModels = searchAssetsResponseModel != null
				? searchAssetsResponseModel.transformToWeasisAssetModels() : new ArrayList<>();

		// Check if already installed on the server
		weasisAssetModels.forEach(weasisAssetModel -> {
			if (packageService.doesVersionNumberAlreadyExists(weasisAssetModel.getVersion())) {
				weasisAssetModel.setAlreadyInstalled(true);
			}
		});

		// Apply filters
		return WeasisAssetFilter.applyFilters(weasisAssetModels, filters);
	}

}

// https://nxrm.hisaas.hcuge.ch/repository/weasis-distributions/org/weasis/weasis-distributions/4.5.2.3-SNAPSHOT/weasis-distributions-4.5.2.3-20250307.153937-5.zip

// TODO handle continueToken ?
