package org.viewer.hub.front.views.bundle.repository;

import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.viewer.hub.back.model.asset.WeasisAssetModel;
import org.viewer.hub.back.service.WeasisRepositoryService;
import org.viewer.hub.front.views.bundle.repository.component.WeasisAssetFilter;

@Service
public class WeasisRepositoryLogic {

    // View
    @Setter
    private WeasisRepositoryView weasisRepositoryView;

    private final WeasisRepositoryService weasisRepositoryService;

    @Autowired
    public WeasisRepositoryLogic(WeasisRepositoryService weasisRepositoryService) {
        this.weasisRepositoryService = weasisRepositoryService;
    }


    public Page<WeasisAssetModel> retrieveWeasisAssets(WeasisAssetFilter filter, Pageable pageable) {
        return weasisRepositoryService.retrieveWeasisAssets(filter, pageable);
    }

    public int countWeasisAssets(WeasisAssetFilter filter) {
        return weasisRepositoryService.countWeasisAssets(filter);
    }
}
