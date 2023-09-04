package org.weasis.manager.back.config.properties;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

@ConfigurationProperties(prefix = "environment-override")
@Validated
@AllArgsConstructor
@Getter
public class EnvironmentOverrideProperties {

    @Valid
    private final Map<String, Map<String, String>> override;

}
