package org.viewer.hub.back.service.impl;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.stereotype.Service;
import org.viewer.hub.back.enums.ConnectorAuthType;
import org.viewer.hub.back.enums.ConnectorType;
import org.viewer.hub.back.model.manifest.ArcQuery;
import org.viewer.hub.back.model.manifest.HttpTag;
import org.viewer.hub.back.model.manifest.Manifest;
import org.viewer.hub.back.model.property.ConnectorProperty;
import org.viewer.hub.back.service.ConnectorQueryService;
import org.viewer.hub.back.service.SecurityService;

import java.util.Base64;
import java.util.Objects;

@Service
public class SecurityServiceImpl implements SecurityService {

	// Services
	private final ConnectorQueryService connectorQueryService;

	private final OAuth2AuthorizedClientService oAuth2AuthorizedClientService;

	private final OAuth2AuthorizedClientManager clientCredentialsAuthorizedClientManager;
	// TODO to delete
	private final OAuth2AuthorizedClientManager authorizationCodeAuthorizedClientManager;
	private final ClientRegistrationRepository clientRegistrationRepository;


	@Autowired
	public SecurityServiceImpl(ConnectorQueryService connectorQueryService,
			OAuth2AuthorizedClientService oAuth2AuthorizedClientService,
							   final OAuth2AuthorizedClientManager clientCredentialsAuthorizedClientManager,
							   final OAuth2AuthorizedClientManager authorizationCodeAuthorizedClientManager,
							   final ClientRegistrationRepository clientRegistrationRepository) {
		this.connectorQueryService = connectorQueryService;
		this.oAuth2AuthorizedClientService = oAuth2AuthorizedClientService;
		this.clientCredentialsAuthorizedClientManager = clientCredentialsAuthorizedClientManager;
		this.authorizationCodeAuthorizedClientManager = authorizationCodeAuthorizedClientManager;
		this.clientRegistrationRepository = clientRegistrationRepository;
	}

	@Override
	public void handleManifestAuthentication(Manifest manifest, Authentication authentication) {
		// Loop on each arc ids
		manifest.getArcQueries().forEach(arcQuery -> {

			// Retrieve the connector corresponding to the arc id
			ConnectorProperty connectorProperty = this.connectorQueryService
				.retrieveConnectorFromId(arcQuery.getArcId());

			// Depending on the type of the connector and the type of authentication
			// set the token or basic credentials in the manifest
			if (Objects.equals(ConnectorType.DB, connectorProperty.getType())) {
				String basicPort = StringUtils.isNotBlank(connectorProperty.getDbConnector()
					.getWado()
					.getAuthentication()
					.getBasic()
					.getServer()
					.getPort())
							? ":" + connectorProperty.getDbConnector()
								.getWado()
								.getAuthentication()
								.getBasic()
								.getServer()
								.getPort()
							: "";
				String basicContext = StringUtils.isNotBlank(connectorProperty.getDbConnector()
					.getWado()
					.getAuthentication()
					.getBasic()
					.getServer()
					.getContext())
							? connectorProperty.getDbConnector()
								.getWado()
								.getAuthentication()
								.getBasic()
								.getServer()
								.getContext()
							: "";

				String oAuth2Port = StringUtils.isNotBlank(connectorProperty.getDbConnector()
					.getWado()
					.getAuthentication()
					.getOauth2()
					.getServer()
					.getPort())
							? ":" + connectorProperty.getDbConnector()
								.getWado()
								.getAuthentication()
								.getOauth2()
								.getServer()
								.getPort()
							: "";
				String oAuth2Context = StringUtils.isNotBlank(connectorProperty.getDbConnector()
					.getWado()
					.getAuthentication()
					.getOauth2()
					.getServer()
					.getContext())
							? connectorProperty.getDbConnector()
								.getWado()
								.getAuthentication()
								.getOauth2()
								.getServer()
								.getContext()
							: "";

				handleArcQueryManifestAuthentication(arcQuery, connectorProperty, authentication,
						connectorProperty.getDbConnector().getWado().getAuthentication().getType(),
						String.format("%s%s%s",
								connectorProperty.getDbConnector()
									.getWado()
									.getAuthentication()
									.getBasic()
									.getServer()
									.getUrl(),
								basicPort, basicContext),
						connectorProperty.getDbConnector().getWado().getAuthentication().getBasic().getLogin(),
						connectorProperty.getDbConnector().getWado().getAuthentication().getBasic().getPassword(),
						String.format("%s%s%s",
								connectorProperty.getDbConnector()
									.getWado()
									.getAuthentication()
									.getOauth2()
									.getServer()
									.getUrl(),
								oAuth2Port, oAuth2Context), connectorProperty.getDbConnector()
								.getWado()
								.getAuthentication()
								.getOauth2().getOidcId());
			}
			else if (Objects.equals(ConnectorType.DICOM, connectorProperty.getType())) {
				String basicPort = StringUtils.isNotBlank(connectorProperty.getDicomConnector()
					.getWado()
					.getAuthentication()
					.getBasic()
					.getServer()
					.getPort())
							? ":" + connectorProperty.getDicomConnector()
								.getWado()
								.getAuthentication()
								.getBasic()
								.getServer()
								.getPort()
							: "";
				String basicContext = StringUtils.isNotBlank(connectorProperty.getDicomConnector()
					.getWado()
					.getAuthentication()
					.getBasic()
					.getServer()
					.getContext())
							? connectorProperty.getDicomConnector()
								.getWado()
								.getAuthentication()
								.getBasic()
								.getServer()
								.getContext()
							: "";

				String oAuth2Port = StringUtils.isNotBlank(connectorProperty.getDicomConnector()
					.getWado()
					.getAuthentication()
					.getOauth2()
					.getServer()
					.getPort())
							? ":" + connectorProperty.getDicomConnector()
								.getWado()
								.getAuthentication()
								.getOauth2()
								.getServer()
								.getPort()
							: "";
				String oAuth2Context = StringUtils.isNotBlank(connectorProperty.getDicomConnector()
					.getWado()
					.getAuthentication()
					.getOauth2()
					.getServer()
					.getContext())
							? connectorProperty.getDicomConnector()
								.getWado()
								.getAuthentication()
								.getOauth2()
								.getServer()
								.getContext()
							: "";

				handleArcQueryManifestAuthentication(arcQuery, connectorProperty, authentication,
						connectorProperty.getDicomConnector().getWado().getAuthentication().getType(),
						String.format("%s%s%s",
								connectorProperty.getDicomConnector()
									.getWado()
									.getAuthentication()
									.getBasic()
									.getServer()
									.getUrl(),
								basicPort, basicContext),
						connectorProperty.getDicomConnector().getWado().getAuthentication().getBasic().getLogin(),
						connectorProperty.getDicomConnector().getWado().getAuthentication().getBasic().getPassword(),
						String.format("%s%s%s",
								connectorProperty.getDicomConnector()
									.getWado()
									.getAuthentication()
									.getOauth2()
									.getServer()
									.getUrl(),
								oAuth2Port, oAuth2Context), connectorProperty.getDicomConnector()
								.getWado()
								.getAuthentication()
								.getOauth2().getOidcId());
			}
			else if (Objects.equals(ConnectorType.DICOM_WEB, connectorProperty.getType())) {
				String basicPort = StringUtils.isNotBlank(connectorProperty.getDicomWebConnector()
					.getWadoRs()
					.getAuthentication()
					.getBasic()
					.getServer()
					.getPort())
							? ":" + connectorProperty.getDicomWebConnector()
								.getWadoRs()
								.getAuthentication()
								.getBasic()
								.getServer()
								.getPort()
							: "";
				String basicContext = StringUtils.isNotBlank(connectorProperty.getDicomWebConnector()
					.getWadoRs()
					.getAuthentication()
					.getBasic()
					.getServer()
					.getContext())
							? connectorProperty.getDicomWebConnector()
								.getWadoRs()
								.getAuthentication()
								.getBasic()
								.getServer()
								.getContext()
							: "";

				String oAuth2Port = StringUtils.isNotBlank(connectorProperty.getDicomWebConnector()
					.getWadoRs()
					.getAuthentication()
					.getOauth2()
					.getServer()
					.getPort())
							? ":" + connectorProperty.getDicomWebConnector()
								.getWadoRs()
								.getAuthentication()
								.getOauth2()
								.getServer()
								.getPort()
							: "";
				String oAuth2Context = StringUtils.isNotBlank(connectorProperty.getDicomWebConnector()
					.getWadoRs()
					.getAuthentication()
					.getOauth2()
					.getServer()
					.getContext())
							? connectorProperty.getDicomWebConnector()
								.getWadoRs()
								.getAuthentication()
								.getOauth2()
								.getServer()
								.getContext()
							: "";

				handleArcQueryManifestAuthentication(arcQuery, connectorProperty, authentication,
						connectorProperty.getDicomWebConnector().getWadoRs().getAuthentication().getType(),
						String.format("%s%s%s",
								connectorProperty.getDicomWebConnector()
									.getWadoRs()
									.getAuthentication()
									.getBasic()
									.getServer()
									.getUrl(),
								basicPort, basicContext),
						connectorProperty.getDicomWebConnector().getWadoRs().getAuthentication().getBasic().getLogin(),
						connectorProperty.getDicomWebConnector()
							.getWadoRs()
							.getAuthentication()
							.getBasic()
							.getPassword(),
						String.format("%s%s%s",
								connectorProperty.getDicomWebConnector()
									.getWadoRs()
									.getAuthentication()
									.getOauth2()
									.getServer()
									.getUrl(),
								oAuth2Port, oAuth2Context), connectorProperty.getDicomWebConnector()
								.getWadoRs()
								.getAuthentication()
								.getOauth2().getOidcId());
			}
		});
	}

	/**
	 * Manage manifest authentication in order for Weasis to retrieve the images. <br/>
	 * Rules: <br/>
	 * - if property force basic is set to true, use the basic authentication parameters
	 * (even if the request is authenticated) <br/>
	 * - if property force basic is set to false: <br/>
	 * -- if request is authenticated: set the oauth2 access token of the request in
	 * httpTags and use oauth2 url property <br/>
	 * -- if request is not authenticated: use the basic authentication parameters
	 * @param arcQuery arcQuery to fill
	 * @param connector Connector properties
	 */
	// TODO adapt to dicom web
	private void handleArcQueryManifestAuthentication(ArcQuery arcQuery, ConnectorProperty connector,
			Authentication authentication, ConnectorAuthType connectorAuthType, String basicUrl, String basicWadoLogin,
			String basicWadoPassword, String oauth2Url, String oAuth2OidcId) {

		// Wado url: if request is authenticated, use this url to retrieve images by
		// adding
		// the oauth2 authenticated request access token in the manifest in order
		// for Weasis to retrieve the images => arc query / http tags

		// boolean shouldUseBasic = Objects.equals(ConnectorAuthType.FORCE_BASIC,
		// connector.getDicomConnector().getWado().getAuthentication().getType())
		// || !this.isRequestAuthenticated;

		// TODO FORCE_BASIC à enlever ? si on se base uniquement sur presence ou non du
		// client id registration et/ou authentification pour autorisation code?
		// TODO authentication pour authorisation code

		AuthorizationGrantType authorizationGrantType = StringUtils.isNotBlank(oAuth2OidcId) && clientRegistrationRepository.findByRegistrationId(oAuth2OidcId) != null ?
			clientRegistrationRepository.findByRegistrationId(oAuth2OidcId).getAuthorizationGrantType() : null;

		// TODO FORCE_BASIC à enlever: plus nécessaire ?
		boolean shouldUseBasic = Objects.equals(ConnectorAuthType.FORCE_BASIC, connectorAuthType)
				|| Objects.equals(ConnectorAuthType.BASIC, connectorAuthType)
				// Case the client didn't make an authenticated request: default use basic
				|| (Objects.equals(ConnectorAuthType.OAUTH2, connectorAuthType)
						&& Objects.equals(authorizationGrantType, AuthorizationGrantType.AUTHORIZATION_CODE) && authentication == null) ;

		// Basic authentication: set basic authentication url + encode in base64
		// "login:password" and set it in weblogin field
		if (shouldUseBasic) {
			arcQuery.setBaseUrl(basicUrl);
			// Web login
			if (StringUtils.isNotBlank(basicWadoLogin) && StringUtils.isNotBlank(basicWadoPassword)) {
				// Encode in base64 login:password
				arcQuery.setWebLogin(Base64.getEncoder()
					.encodeToString("%s:%s".formatted(basicWadoLogin.trim(), basicWadoPassword.trim()).getBytes()));
			}
		}
		// Request authenticated and not force to use basic parameters: use oAuth2 access
		// token of the authenticated request and set it in the httpTag field
		else {
			arcQuery.setBaseUrl(oauth2Url);
			arcQuery.getHttpTags()
				.add(new HttpTag(HttpHeaders.AUTHORIZATION, "%s %s".formatted(
						OAuth2AccessToken.TokenType.BEARER.getValue(),
						authorizationGrantType != null &&
						Objects.equals(authorizationGrantType, AuthorizationGrantType.CLIENT_CREDENTIALS) ?
								// Client credentials
								retrieveAccessTokenClientCredentials(oAuth2OidcId)
								// Authorisation code // TODO to test
								: retrieveAccessTokenAuthorizationCode(oAuth2OidcId, authentication))));
		}
	}

	/**
	 * If authenticated: retrieve the access token to use it when building the manifest
	 * @param authentication Authentication
	 * @return access token found
	 */
	// TODO à retester pour authorization code
	private String retrieveAccessTokenAuthorizationCode(String clientRegistrationId, Authentication authentication) {
		String accessTokenFound = null;
		if (authentication != null) {
			OAuth2AuthorizedClient authorizedClient = this.oAuth2AuthorizedClientService
				.loadAuthorizedClient(/*"keycloak"*/clientRegistrationId, authentication.getName());
			accessTokenFound = authorizedClient != null && authorizedClient.getAccessToken() != null
					? authorizedClient.getAccessToken().getTokenValue() : null;
		}
		return accessTokenFound;

	}

	/**
	 * Retrieve the access token
	 * @param clientRegistrationId Client Registration Id
	 * @return access token found
	 */
	private String retrieveAccessTokenClientCredentials(String clientRegistrationId) {
		String accessTokenFound = null;
		if (clientRegistrationId != null) {
			OAuth2AuthorizedClient authorizedClient = clientCredentialsAuthorizedClientManager.authorize(OAuth2AuthorizeRequest.withClientRegistrationId(clientRegistrationId)
					.principal("weasis")
					.build());

//			OAuth2AuthorizedClient authorizedClient = this.oAuth2AuthorizedClientService
//				.loadAuthorizedClient(clientRegistrationId, principal);
			accessTokenFound = authorizedClient != null && authorizedClient.getAccessToken() != null
					? authorizedClient.getAccessToken().getTokenValue() : null;
		}
		return accessTokenFound;
	}

}
