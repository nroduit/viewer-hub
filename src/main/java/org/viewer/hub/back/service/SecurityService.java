package org.viewer.hub.back.service;

import org.springframework.security.core.Authentication;
import org.viewer.hub.back.model.manifest.Manifest;

public interface SecurityService {

	void handleManifestAuthentication(Manifest manifest, Authentication authentication);

}
