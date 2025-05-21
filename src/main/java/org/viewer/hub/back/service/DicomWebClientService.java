package org.viewer.hub.back.service;

import org.springframework.web.reactive.function.client.WebClient;
import org.viewer.hub.back.model.property.ConnectorProperty;

public interface DicomWebClientService {

	WebClient buildWebClientWadoRs(ConnectorProperty connectorProperty);

	WebClient buildWebClientQidoRs(ConnectorProperty connectorProperty);

}
