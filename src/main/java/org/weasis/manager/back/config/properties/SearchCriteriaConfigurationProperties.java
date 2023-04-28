package org.weasis.manager.back.config.properties;

import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConstructorBinding;
import org.springframework.validation.annotation.Validated;
import org.weasis.manager.back.enums.QueryLevelType;

/**
 * Manage the configuration for the search criteria
 */
@Validated
@ConfigurationProperties(prefix = "search-criteria")
@ConstructorBinding
public class SearchCriteriaConfigurationProperties {

	// Used to deactivate some search criteria levels
	private Set<QueryLevelType> deactivated;

	/**
	 * Constructor
	 * @param deactivated deactivate some search criteria levels
	 */
	public SearchCriteriaConfigurationProperties(Set<QueryLevelType> deactivated) {
		this.deactivated = deactivated;
	}

	public Set<QueryLevelType> getDeactivated() {
		return deactivated;
	}

	public void setDeactivated(Set<QueryLevelType> deactivated) {
		this.deactivated = deactivated;
	}

}
