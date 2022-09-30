package org.weasis.manager.back.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.model.WeasisIHESearchCriteria;
import org.weasis.manager.back.model.WeasisSearchCriteria;
import org.weasis.manager.back.service.DisplayService;

@RestController
@RequestMapping(EndPoint.DISPLAY_PATH)
@Tag(name = "Display", description = "API Endpoints for managing display")
@Slf4j
@Validated
public class DisplayController {

	// Services
	private final DisplayService displayService;

	@Autowired
	public DisplayController(DisplayService displayService) {
		this.displayService = displayService;
	}

	@GetMapping(value = "/IHEInvokeImageDisplay")
	public RedirectView launchWeasisWithIHEParameters(@Valid WeasisIHESearchCriteria weasisIHESearchCriteria) {

		// Return url par redirectview (si ca fonctionne???? pas sur.. sinon utilisation
		// de sendRedirect..)

		// String launcherUrlStr = "weasis://$dicom:get -r";

		// weasisIHESearchCriteria.setIHERequest(true);

		return new RedirectView(displayService.retrieveWeasisLaunchUrl(weasisIHESearchCriteria));
	}

	@GetMapping(value = "/weasis")
	public /*RedirectView*/ String launchWeasisWithoutIHEParameters(@Valid WeasisSearchCriteria weasisSearchCriteria) {

		// TODO: to set back and test with Weasis because postman request web and not weasis protocol
//		return new RedirectView(displayService.retrieveWeasisLaunchUrl(weasisSearchCriteria));
		return displayService.retrieveWeasisLaunchUrl(weasisSearchCriteria);
	}

}
