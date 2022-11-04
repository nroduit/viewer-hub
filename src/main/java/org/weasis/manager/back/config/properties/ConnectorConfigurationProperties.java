package org.weasis.manager.back.config.properties;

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

	/**
	 * Constructor
	 * @param config corresponds to the mapping of properties with the config server
	 */
	public ConnectorConfigurationProperties(LinkedHashMap<String, ConnectorProperty> config) {
		// Populate id for Connector property
		config.forEach((key, connectorProperty) -> connectorProperty.setId(key));
		this.config = config;
		// TODO to delete
		// this.config.get("vna").getDicomConnector().setAet("DEV-ARC-DS3");
		// this.config.get("vna").getDicomConnector().setHost("vmld-00047.hcuge.ch");
	}

	/**
	 * Retrieve connectors
	 * @return mapping between connector id and connector properties
	 */
	public LinkedHashMap<String, ConnectorProperty> getConnectors() {
		return config;
	}

	/**
	 * Check if the config in the config server contains the id in parameter
	 * @param connectorId Connector id to check
	 * @return true if the connector id exists
	 */
	public boolean containsConnectorId(String connectorId) {
		return config.containsKey(connectorId);
	}

}
