package org.viewer.hub.back.enums;

import lombok.Getter;

/**
 * Define the type of connection to use when using a service of a connector(wado-rs,
 * wado-uri, stow-rs)
 */
@Getter
public enum ConnectorAuthType {

	// Basic authentication
	BASIC,
	// Oauth2 authentication
	OAUTH2,
	// Used in case of an authorization code oauth2 registration to force usage of basic
	// authentication parameters to
	// retrieve images (even if request is authenticated) instead of using oauth2 config
	FORCE_BASIC;

}