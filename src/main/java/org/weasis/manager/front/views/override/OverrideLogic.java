package org.weasis.manager.front.views.override;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.service.OverrideConfigService;

/**
 * Logic managing override of package configuration
 */
@Service
public class OverrideLogic {

	// View
	private OverrideView overrideView;

	// Service
	private final OverrideConfigService overrideConfigService;

	@Autowired
	public OverrideLogic(final OverrideConfigService overrideConfigService) {
		this.overrideConfigService = overrideConfigService;
		this.overrideView = null;
	}

	public OverrideView getOverrideView() {
		return overrideView;
	}

	public void setOverrideView(OverrideView overrideView) {
		this.overrideView = overrideView;
	}

}
