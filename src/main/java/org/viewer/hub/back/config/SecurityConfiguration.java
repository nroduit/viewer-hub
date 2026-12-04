/*
 *  Copyright (c) 2022-2026 Weasis Team and other contributors.
 *
 *  This program and the accompanying materials are made available under the terms of the Eclipse
 *  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 *  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.viewer.hub.back.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.context.ShutdownEndpoint;
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.viewer.hub.back.constant.EndPoint;
import org.viewer.hub.back.constant.Token;
import org.viewer.hub.back.security.OpenIdConnectLogoutHandler;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Slf4j
public class SecurityConfiguration {

	private static final String LOGIN_URL = "/login";

	@Value("${spring.security.oauth2.client.provider.keycloak.jwk-set-uri}")
	private String jwkSetUri;

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			// Disables cross-site request forgery (CSRF) protection for main route and
			// login
			.csrf(csrf -> csrf.ignoringRequestMatchers(
					PathPatternRequestMatcher.withDefaults().matcher(EndPoint.ALL_REMAINING_PATH),
					PathPatternRequestMatcher.withDefaults().matcher(LOGIN_URL)))
			.authorizeHttpRequests(authorize -> authorize
				// TODO: currently no security on these endpoints: find a way for Weasis
				// (kiosque) + wait for secured client requests
				.requestMatchers(PathPatternRequestMatcher.withDefaults().matcher("/actuator/**"),
						// Controllers
						PathPatternRequestMatcher.withDefaults().matcher(EndPoint.DISPLAY_PATH),
						PathPatternRequestMatcher.withDefaults().matcher(EndPoint.DISPLAY_PATH + EndPoint.WEASIS_PATH),
						PathPatternRequestMatcher.withDefaults()
							.matcher(EndPoint.DISPLAY_PATH + EndPoint.IHE_INVOKE_IMAGE_DISPLAY_PATH),
						// PathPatternRequestMatcher.withDefaults().matcher(EndPoint.GROUP_PATH
						// +
						// EndPoint.ALL_REMAINING_PATH),
						PathPatternRequestMatcher.withDefaults()
							.matcher(EndPoint.LAUNCH_CONFIG_PATH + EndPoint.ALL_REMAINING_PATH),
						PathPatternRequestMatcher.withDefaults()
							.matcher(EndPoint.PREFERENCES_PATH + EndPoint.ALL_REMAINING_PATH),
						PathPatternRequestMatcher.withDefaults()
							.matcher(EndPoint.MANIFEST_PATH + EndPoint.ALL_REMAINING_PATH),
						// PathPatternRequestMatcher.withDefaults().matcher(EndPoint.MODULES_PATH
						// +
						// EndPoint.ALL_REMAINING_PATH),
						PathPatternRequestMatcher.withDefaults()
							.matcher(EndPoint.OVERRIDE_CONFIG_PATH + EndPoint.ALL_REMAINING_PATH),
						PathPatternRequestMatcher.withDefaults()
							.matcher(EndPoint.STATISTIC_PATH + EndPoint.ALL_REMAINING_PATH),
						// PathPatternRequestMatcher.withDefaults().matcher(EndPoint.TARGET_PATH
						// +
						// EndPoint.ALL_REMAINING_PATH),
						weasisResourcesMatcher())
				.permitAll()
				.requestMatchers(EndpointRequest.to(ShutdownEndpoint.class))
				.denyAll()
				.anyRequest()
				.authenticated())
			.oauth2Login(oauth2Login -> oauth2Login.userInfoEndpoint(
					// Extract roles from access token
					userInfoEndpoint -> userInfoEndpoint.oidcUserService(this.oidcUserService())))
			// Handle logout
			.logout(logout -> logout.addLogoutHandler(new OpenIdConnectLogoutHandler()));

		return http.build();
	}

	/**
	 * Resources downloaded by Weasis without login; the admin UI routes under /weasis
	 * stay secured.
	 */
	static RequestMatcher weasisResourcesMatcher() {
		return new OrRequestMatcher(
				PathPatternRequestMatcher.withDefaults().matcher(EndPoint.WEASIS_PACKAGE_RESOURCES_PATH),
				PathPatternRequestMatcher.withDefaults().matcher(EndPoint.WEASIS_I18N_RESOURCES_PATH),
				PathPatternRequestMatcher.withDefaults().matcher(EndPoint.WEASIS_MAPPING_MINIMAL_VERSION_PATH));
	}

	/**
	 * Extract roles from access token and set authorities in the authenticated user
	 * @return OAuth2UserService
	 */
	private OAuth2UserService<OidcUserRequest, OidcUser> oidcUserService() {
		final OidcUserService oidcUserService = new OidcUserService();
		return userRequest -> {
			// Get the user from the request
			OidcUser oidcUser = oidcUserService.loadUser(userRequest);

			// Decode access token
			Jwt jwt = this.decodeAccessToken(userRequest.getAccessToken());

			// Retrieve roles from access token
			Set<SimpleGrantedAuthority> grantedAuthoritiesFromAccessToken = this.retrieveRolesFromAccessToken(jwt);

			// Log no roles found
			if (grantedAuthoritiesFromAccessToken.isEmpty()) {
				LOG.warn("No roles found from access token");
			}

			// Update the user with roles found
			return new DefaultOidcUser(grantedAuthoritiesFromAccessToken, oidcUser.getIdToken(),
					oidcUser.getUserInfo());
		};
	}

	/**
	 * Decode access token
	 * @param accessToken Access token to decode
	 * @return access token decoded
	 */
	private Jwt decodeAccessToken(OAuth2AccessToken accessToken) {
		return NimbusJwtDecoder.withJwkSetUri(this.jwkSetUri).build().decode(accessToken.getTokenValue());
	}

	/**
	 * Retrieve roles from access token
	 * @param jwt access token
	 * @return Roles found
	 */
	Set<SimpleGrantedAuthority> retrieveRolesFromAccessToken(Jwt jwt) {
		// Build roles
		return Optional.ofNullable(jwt.getClaims())
			.map(claims -> (Map<String, Object>) claims.get(Token.RESOURCE_ACCESS))
			.map(resourceAccess -> (Map<String, Object>) resourceAccess.get(Token.RESOURCE_NAME))
			.map(resourceNameMap -> (List<String>) resourceNameMap.get(Token.ROLES))
			.orElse(Collections.emptyList())
			.stream()
			.map(roleName -> "%s%s".formatted(Token.PREFIX_ROLE, roleName))
			.map(SimpleGrantedAuthority::new)
			.collect(Collectors.toSet());
	}

}