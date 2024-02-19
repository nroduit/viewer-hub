package org.weasis.manager.back.controller;

import ch.hcuge.springcloud.logging.MDC;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.service.ManifestService;

import static net.logstash.logback.argument.StructuredArguments.kv;

/**
 * Controller managing the manifest
 */
@RestController
@RequestMapping(EndPoint.MANIFEST_PATH)
@Tag(name = "Manifest", description = "API Endpoints for Manifest")
@Slf4j
@Validated
public class ManifestController {

	// Services
	private final ManifestService manifestService;

	/**
	 * Autowired constructor
	 * @param manifestService Manifest service
	 */
	@Autowired
	public ManifestController(final ManifestService manifestService) {
		this.manifestService = manifestService;
	}

	/**
	 * Retrieve manifest corresponding to the key and produce it as xml format
	 * @param key Key of the manifest to retrieve
	 * @return Xml manifest found
	 */
	@GetMapping
	public Manifest retrieveXmlManifest(@Valid @NotBlank String key) {

		Manifest manifest = manifestService.retrieveManifest(key);

		if (manifest != null && manifest.getStartManifestRequest() != null) {
			log.info("Test duration", kv(MDC.PROCESSING_TIME.getKey(), manifest.retrieveDurationFromStartRequest()));
		}

		return manifest;
	}

}
