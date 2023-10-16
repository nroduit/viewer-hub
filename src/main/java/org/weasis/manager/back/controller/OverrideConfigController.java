package org.weasis.manager.back.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.weasis.manager.back.constant.EndPoint;
import org.weasis.manager.back.entity.WeasisPropertyEntity;
import org.weasis.manager.back.entity.serializer.WeasisPropertyEntitySerializer;
import org.weasis.manager.back.service.OverrideConfigService;
import org.weasis.manager.back.util.JacksonUtil;

import java.util.stream.Collectors;

/**
 * Controller managing override of Weasis configuration
 */
@RestController
@RequestMapping(EndPoint.OVERRIDE_CONFIG_PATH)
@Tag(name = "Override config", description = "API Endpoints for managing override of Weasis configuration")
@Slf4j
@Validated
@RefreshScope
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

	@GetMapping(value = "/properties", produces = { MediaType.TEXT_PLAIN_VALUE })
	public ResponseEntity<byte[]> retrieveConfigurationProperties(@RequestParam @NotNull Long packageVersionId,
			@RequestParam(required = false) Long launchConfigId, @RequestParam(required = false) Long groupId) {
		// In order to produce a file
		HttpHeaders responseHeaders = new HttpHeaders();
		responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=%s".formatted(weasisConfigFileName));

		// Call service to retrieve the corresponding properties, build properties bytes
		// and return the response with headers
		return new ResponseEntity<>(overrideConfigService.retrieveProperties(packageVersionId, launchConfigId, groupId)
			.getWeasisPropertyEntities()
			.stream()
			.map(p -> JacksonUtil.customPropertiesSerializer(p,
					new WeasisPropertyEntitySerializer(WeasisPropertyEntity.class), WeasisPropertyEntity.class))
			.collect(Collectors.joining())
			.getBytes(), responseHeaders, HttpStatus.OK);
	}

}
