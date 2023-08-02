/*
 * Copyright 2014-2021 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.weasis.manager.back.config;

import ch.hcuge.springcloud.security.oauth2.resource.keycloak.KeycloakJwtGrantedAuthoritiesConverter;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.boot.actuate.context.ShutdownEndpoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

// TODO to clean
//@Configuration
//@EnableWebSecurity
// public class SecurityConfiguration extends WebSecurityConfigurerAdapter {
//
// private static final String LOGIN_URL = "/login";
//
// @Override
// protected void configure(HttpSecurity http) throws Exception {
// http.csrf().ignoringAntMatchers("/**",
// LOGIN_URL).and().authorizeRequests().anyRequest().permitAll();
// }
//
// @Override
// public void configure(WebSecurity web) {
// // Access to static resources, bypassing Spring security.
// web.ignoring().antMatchers("/VAADIN/**",
// // the standard favicon URI
// "/favicon.ico",
// // web application manifest
// "/manifest.webmanifest", "/sw.js", "/offline.html",
// "/sw-runtime-resources-precache.js",
// // icons and images
// "/icons/logo**", "/logo/weasis.svg");
// }
//
// }

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

	private static final String LOGIN_URL = "/login";

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http,
			KeycloakJwtGrantedAuthoritiesConverter keycloakJwtGrantedAuthoritiesConverter) throws Exception {
		// @formatter:off
		http
				.csrf(csrf -> csrf.ignoringRequestMatchers(AntPathRequestMatcher.antMatcher("/**"),AntPathRequestMatcher.antMatcher(LOGIN_URL)))
				.authorizeHttpRequests((authorize) -> authorize
								.requestMatchers(new AntPathRequestMatcher("/actuator/**")).permitAll()
						.requestMatchers(EndpointRequest.to(ShutdownEndpoint.class)).denyAll()
						// TODO currently no security: find a way for Weasis (kiosque)
//						.anyRequest().authenticated()
								.anyRequest().permitAll())
//				.oauth2ResourceServer(oauth2 ->
//						oauth2
//								.jwt()
//								.jwtAuthenticationConverter(keycloakConverter.grantedAuthoritiesExtractor())
//				)
		;

		// @formatter:on
		return http.build();
	}

}