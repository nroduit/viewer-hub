package org.weasis.manager.back.config.properties;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

@ConfigurationProperties(prefix = "environment-override")
@Validated
@Getter
@Setter
public class EnvironmentOverrideProperties {

	@Valid
	private Map<String, Map<String, String>> override;

}
