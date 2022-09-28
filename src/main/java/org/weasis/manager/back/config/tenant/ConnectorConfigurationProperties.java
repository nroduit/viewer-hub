package org.weasis.manager.back.config.tenant;

import java.util.LinkedHashMap;
import javax.validation.Valid;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConstructorBinding;
import org.springframework.validation.annotation.Validated;
import org.weasis.manager.back.model.property.ConnectorProperty;

@ConfigurationProperties(prefix = "connector")
@ConstructorBinding
@Validated
public class ConnectorConfigurationProperties {

	@Valid
	private final LinkedHashMap<String, ConnectorProperty> config;

	public ConnectorConfigurationProperties(LinkedHashMap<String, ConnectorProperty> config) {
		this.config = config;
	}

	public LinkedHashMap<String, ConnectorProperty> getConnectors() {
		return config;
	}

}
