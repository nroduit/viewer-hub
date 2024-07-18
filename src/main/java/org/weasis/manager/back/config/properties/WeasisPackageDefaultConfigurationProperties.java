package org.weasis.manager.back.config.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import org.weasis.manager.back.model.validator.ValidQualifierProperty;

/**
 * Configuration properties model of default packaging version
 */
@Validated
@ConfigurationProperties(prefix = "weasis.package.version.default")
@ValidQualifierProperty
public class WeasisPackageDefaultConfigurationProperties {

	// Number of the model
	// example: xx.xx.xx
	@NotBlank
	@Pattern(regexp = "^[0-9]{1,4}\\.[0-9]{1,4}\\.[0-9]{1,4}")
	private String number;

	// If not null or blank, check that contains "-" as first character
	// example: -TEST
	private String qualifier;

	public String getNumber() {
		return this.number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	public String getQualifier() {
		return this.qualifier;
	}

	public void setQualifier(String qualifier) {
		this.qualifier = qualifier != null && qualifier.trim().isBlank() ? null : qualifier;
	}

}
