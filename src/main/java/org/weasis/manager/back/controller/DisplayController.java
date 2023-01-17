package org.weasis.manager.back.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.model.WeasisIHESearchCriteria;
import org.weasis.manager.back.model.WeasisSearchCriteria;
import org.weasis.manager.back.service.CryptographyService;
import org.weasis.manager.back.service.DisplayService;

/**
 * Controller managing the display of weasis
 */
@RestController
@RequestMapping(EndPoint.DISPLAY_PATH)
@Tag(name = "Display", description = "API Endpoints for managing display")
@Slf4j
@Validated
public class DisplayController {

	// Services
	private final DisplayService displayService;

	private final CryptographyService cryptographyService;

	/**
	 * Autowired constructor
	 * @param displayService Display service
	 * @param cryptographyService Cryptography service
	 */
	@Autowired
	public DisplayController(final DisplayService displayService, final CryptographyService cryptographyService) {
		this.displayService = displayService;
		this.cryptographyService = cryptographyService;
	}

	/**
	 * Launch Weasis depending on IHE search criteria
	 * @param weasisIHESearchCriteria Weasis IHE Search Criteria
	 * @param extCfg Ext config
	 * @return Launch weasis with the weasis command thanks to the weasis launch url.
	 * Build also the manifest corresponding to the search criteria if not present in the
	 * cache.
	 */
	@GetMapping(value = "/IHEInvokeImageDisplay"/*
												 * , consumes = {
												 * ApiVersion.V1_APPLICATION_JSON_VALUE }
												 */)
	public RedirectView launchWeasisWithIHEParameters(@Valid WeasisIHESearchCriteria weasisIHESearchCriteria,
			@RequestParam(value = "ext-cfg", required = false) String extCfg) {
		// TODO: workaround=> currently not working if in the search criteria model : due
		// to hyphen => cf PackageServiceImpl to fix => to do JacksonConfig
		weasisIHESearchCriteria.setExtCfg(extCfg);
		// If encoding enabled decode values
		cryptographyService.decode(weasisIHESearchCriteria);
		return new RedirectView(displayService.retrieveWeasisLaunchUrl(weasisIHESearchCriteria));
	}

	/**
	 * Launch Weasis depending on search criteria
	 * @param weasisSearchCriteria Weasis Search Criteria
	 * @param extCfg Ext config
	 * @return Launch weasis with the weasis command thanks to the weasis launch url.
	 * Build also the manifest corresponding to the search criteria if not present in the
	 * cache.
	 */
	@GetMapping(
			value = "/weasis"/* , consumes = { ApiVersion.V1_APPLICATION_JSON_VALUE } */)
	public RedirectView launchWeasisWithoutIHEParameters(@Valid WeasisSearchCriteria weasisSearchCriteria,
			@RequestParam(value = "ext-cfg", required = false) String extCfg) {
		// TODO: workaround=> currently not working if in the search criteria model : due
		// to hyphen => cf PackageServiceImpl to fix => to do JacksonConfig
		weasisSearchCriteria.setExtCfg(extCfg);
		// If encoding enabled decode values
		cryptographyService.decode(weasisSearchCriteria);
		return new RedirectView(displayService.retrieveWeasisLaunchUrl(weasisSearchCriteria));
	}

	@PostMapping(value = "/IHEInvokeImageDisplay"/*
													 * , consumes = { ApiVersion.
													 * V1_APPLICATION_JSON_VALUE }
													 */)
	public RedirectView launchWeasisWithIHEParameters(
			@RequestBody @Valid WeasisIHESearchCriteria weasisIHESearchCriteria) {
		return launchWeasisWithIHEParameters(weasisIHESearchCriteria, weasisIHESearchCriteria.getExtCfg());
	}

	@PostMapping(
			value = "/weasis"/* , consumes = { ApiVersion.V1_APPLICATION_JSON_VALUE } */ )
	public RedirectView launchWeasisWithoutIHEParameters(
			@RequestBody @Valid WeasisSearchCriteria weasisSearchCriteria) {
		return launchWeasisWithoutIHEParameters(weasisSearchCriteria, weasisSearchCriteria.getExtCfg());
	}

}
