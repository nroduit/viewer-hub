package org.viewer.hub.back.enums;

import lombok.Getter;

/**
 * Define the type of authentication for the connector: basic, oauth2 (for
 * client_credential and authorization_code)
 */
@Getter
public enum ConnectorAuthType {

	// Basic authentication
	BASIC,
	// Oauth2 authentication
	OAUTH2,
	// Used in case of an authorization code oauth2 registration to force usage of basic
	// authentication parameters to retrieve images (even if request is authenticated)
	// instead of using oauth2 config
	// TODO: still needed ? as by default, if request is not authenticated for
	// authorization_code, it will use basic authentication
	FORCE_BASIC;

}