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
		// Populate id for Connector property
		config.forEach((key, connectorProperty) -> connectorProperty.setId(key));
		this.config = config;
		// TODO to delete
		// this.config.get("vna").getDicomConnector().setAet("DEV-ARC-DS3");
		// this.config.get("vna").getDicomConnector().setHost("vmld-00047.hcuge.ch");
	}

	public LinkedHashMap<String, ConnectorProperty> getConnectors() {
		return config;
	}

	public boolean containsConnectorId(String connectorId){
		return config.containsKey(connectorId);
	}

}
