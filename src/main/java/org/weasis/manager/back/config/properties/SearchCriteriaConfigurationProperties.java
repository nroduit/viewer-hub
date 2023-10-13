package org.weasis.manager.back.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import org.weasis.manager.back.enums.QueryLevelType;

import java.util.Set;

/**
 * Manage the configuration for the search criteria
 */
@Validated
@ConfigurationProperties(prefix = "search-criteria")
@Getter
@Setter
public class SearchCriteriaConfigurationProperties {

	// Used to deactivate some search criteria levels
	private Set<QueryLevelType> deactivated;

}
