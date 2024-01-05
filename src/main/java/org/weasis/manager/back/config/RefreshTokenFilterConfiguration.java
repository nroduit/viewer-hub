package org.weasis.manager.back.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;
import java.time.Instant;

@Configuration
public class RefreshTokenFilterConfiguration {

    /**
	 * If token expired, reset the authentication in order to force OAuth2 to login
	 * again and get a new fresh access token when using oauth2Login in SecurityConfiguration
	 * @return refresh token filter
	 */
    @Bean
    public GenericFilterBean refreshTokenFilter() {
        return new GenericFilterBean() {
            @Override
            public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (isTokenFromAuthenticationContextExpired(authentication)) {
                        SecurityContextHolder.getContext().setAuthentication(null);
                }
                filterChain.doFilter(servletRequest, servletResponse);
            }
		};
    }

    /**
     * Check if the token from the authentication context is expired
     * @param authentication Authentication
     * @return true if token is expired
     */
	private static boolean isTokenFromAuthenticationContextExpired(Authentication authentication) {
		return authentication instanceof OAuth2AuthenticationToken
				&& authentication.getPrincipal() != null
				&& ((DefaultOidcUser) (authentication.getPrincipal())).getIdToken() != null
				&& ((DefaultOidcUser) (authentication.getPrincipal())).getIdToken().getExpiresAt() != null
				&& ((DefaultOidcUser) (authentication.getPrincipal())).getIdToken().getExpiresAt().isBefore(Instant.now());
	}

}