package org.weasis.manager.back.config.audit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing(auditorAwareRef="auditorProvider")
public class AuditorAwareConfiguration {
    
    private final AuditorAwareImpl auditorAware;

    @Autowired
    public AuditorAwareConfiguration(final AuditorAwareImpl auditorAware) {
        this.auditorAware = auditorAware;
    }

    @Bean
    AuditorAware<String> auditorProvider() {
        return auditorAware;
    }

}