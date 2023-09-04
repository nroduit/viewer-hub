package org.weasis.manager;

import com.vaadin.flow.spring.annotation.EnableVaadin;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.weasis.manager.back.config.properties.ConnectorConfigurationProperties;
import org.weasis.manager.back.config.properties.EnvironmentOverrideProperties;
import org.weasis.manager.back.config.properties.SearchCriteriaConfigurationProperties;
import org.weasis.manager.back.config.properties.WeasisPackageDefaultConfigurationProperties;

@SpringBootApplication
@EnableVaadin(value = "org.weasis.manager")
@EnableAsync
@EnableConfigurationProperties({ ConnectorConfigurationProperties.class,
		WeasisPackageDefaultConfigurationProperties.class, SearchCriteriaConfigurationProperties.class,
		EnvironmentOverrideProperties.class })
@EnableCaching
@EnableScheduling
public class WeasisManagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(WeasisManagerApplication.class, args);
	}

}
