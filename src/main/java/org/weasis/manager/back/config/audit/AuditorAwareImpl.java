package org.weasis.manager.back.config.audit;

import ch.hcuge.springcloud.security.oauth2.service.JWTSecurityService;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuditorAwareImpl implements AuditorAware<String> {

    private final JWTSecurityService jwtSecurityService;

    private final String applicationName;

    @Autowired
    public AuditorAwareImpl(final JWTSecurityService jwtSecurityService,
			@Value("${spring.application.name}") String applicationName) {
        this.jwtSecurityService = jwtSecurityService;
        this.applicationName = applicationName;
    }

    @Override
    public Optional<String> getCurrentAuditor() {
        String by = this.applicationName;
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() != null && authentication.isAuthenticated()) {
            by = this.jwtSecurityService.getClientId(authentication).orElse(this.applicationName);
        }
        return Optional.of(by);
    }

}