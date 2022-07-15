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

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

//@EnableWebFluxSecurity
//@EnableReactiveMethodSecurity
@EnableWebSecurity
@Configuration
public class SecurityConfiguration extends WebSecurityConfigurerAdapter {

	// @Bean
	// ReactiveKeycloakConverter
	// reactiveKeycloakConverter(@Value("${spring.application.name}") String
	// applicationName) {
	// return new ReactiveKeycloakConverter(applicationName);
	// }

	private static final String LOGIN_URL = "/login";

	@Override
	protected void configure(HttpSecurity http) throws Exception {
		http.formLogin().disable().csrf().ignoringAntMatchers("/", LOGIN_URL).and().authorizeRequests().anyRequest()
				.permitAll().and().formLogin().disable().httpBasic().disable();
	}

	@Override
	public void configure(WebSecurity web) {
		// Access to static resources, bypassing Spring security.
		web.ignoring().antMatchers("/VAADIN/**",
				// the standard favicon URI
				"/favicon.ico",
				// web application manifest
				"/manifest.webmanifest", "/sw.js", "/offline.html", "/sw-runtime-resources-precache.js",
				// icons and images
				"/icons/logo**",
				// TODO: mettre image / logo
				"/img/karnak.png");
	}

	// @Bean
	// SecurityWebFilterChain springWebFilterChain(ServerHttpSecurity http) {
//		// @formatter:off
////			http
////				.csrf().disable()
////				.authorizeExchange()
////				.matchers(EndpointRequest.to(ShutdownEndpoint.class)).denyAll()
////				.matchers(EndpointRequest.to(HealthEndpoint.class, InfoEndpoint.class)).permitAll()
////				.pathMatchers("/actuator/**").permitAll()
////				.pathMatchers(ReactiveOpenapiSecurityConfiguration.OPENAPI_REACTIVE_PATH_PATTERN).permitAll()
////				.anyExchange().authenticated()
////				.and().oauth2Client()
////				.and().oauth2ResourceServer(oauth2 -> oauth2.jwt()
////							.jwtAuthenticationConverter(reactiveKeycloakConverter.grantedAuthoritiesExtractor()));
//		http.formLogin().disable()
//				.csrf().disable().authorizeExchange().anyExchange().permitAll().and().formLogin().disable().httpBasic().disable();
//		// @formatter:on
	// return http.build();
	// }

}
