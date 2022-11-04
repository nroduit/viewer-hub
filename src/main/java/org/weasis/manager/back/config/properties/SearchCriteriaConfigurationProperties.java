package org.weasis.manager.back.config.properties;

import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConstructorBinding;
import org.springframework.validation.annotation.Validated;
import org.weasis.manager.back.enums.QueryLevelType;

@Validated
@ConfigurationProperties(prefix = "search-criteria")
@ConstructorBinding
public class SearchCriteriaConfigurationProperties {

	private Set<QueryLevelType> deactivated;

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
