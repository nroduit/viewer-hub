package org.weasis.manager.back.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.dataformat.javaprop.JavaPropsMapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.service.OverrideConfigService;

/**
 * Controller managing override of Weasis configuration
 */
@RestController
@RequestMapping(EndPoint.OVERRIDE_CONFIG_PATH)
@Tag(name = "Override config", description = "API Endpoints for managing override of Weasis configuration")
@Slf4j
@Validated
public class OverrideConfigController {

	@Value("${weasis.config.filename:config.properties}")
	private String weasisConfigFileName;

	// Services
	private final OverrideConfigService overrideConfigService;

	/**
	 * Autowired constructor
	 * @param overrideConfigService Service managing override of Weasis configuration
	 */
	@Autowired
	public OverrideConfigController(final OverrideConfigService overrideConfigService) {
		this.overrideConfigService = overrideConfigService;
	}

	@PostMapping(consumes = { MediaType.APPLICATION_JSON_VALUE }, produces = { MediaType.APPLICATION_JSON_VALUE })
	public OverrideConfigEntity createOverride(@RequestBody @Valid OverrideConfigEntity overrideConfig) {
		return overrideConfigService.create(overrideConfig);
	}

	@PutMapping(consumes = { MediaType.APPLICATION_JSON_VALUE }, produces = { MediaType.APPLICATION_JSON_VALUE })
	public OverrideConfigEntity updateOverride(@RequestBody @Valid OverrideConfigEntity overrideConfig) {
		return overrideConfigService.update(overrideConfig);
	}

	@GetMapping(value = "/properties", produces = { MediaType.TEXT_PLAIN_VALUE })
	public ResponseEntity<byte[]> retrieveConfigurationProperties(@RequestParam @NotNull Long packageVersionId,
			@RequestParam(required = false) Long launchConfigId, @RequestParam(required = false) Long groupId)
			throws JsonProcessingException {
		// Retrieve the model from the cache corresponding to the package version +
		// qualifier + launchConfig + groups of the user requested
		// TODO temp for tests: replace by getting from cache the right package version +
		// qualifier + launchConfig + groups of the user
		// example get from cache key 1-137-2 => return FelixWeasisConfigProperties model
		// FelixWeasisConfigProperties felixWeasisConfigProperties = new
		// FelixWeasisConfigProperties();
		// felixWeasisConfigProperties.getWeasis().setName("test name !!!");
		//
		// OverrideConfigEntity overrideConfigEntity = new OverrideConfigEntity();
		// overrideConfigEntity.setName("test name !!!");

		// In order to produce a file
		HttpHeaders responseHeaders = new HttpHeaders();
		responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=%s".formatted(weasisConfigFileName));

		// Call service to retrieve the corresponding properties, build properties bytes
		// and return the response with headers
		return new ResponseEntity<>(
				new JavaPropsMapper().writeValueAsBytes(
						overrideConfigService.retrieveProperties(packageVersionId, launchConfigId, groupId)),
				responseHeaders, HttpStatus.OK);
	}

}
