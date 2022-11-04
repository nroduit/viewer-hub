package org.weasis.manager.back.config.properties;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import org.weasis.manager.back.model.validator.ValidQualifierProperty;

@Validated
@ConfigurationProperties(prefix = "weasis.package.version.default")
@ValidQualifierProperty
public class WeasisPackageDefaultConfigurationProperties {

	@NotBlank
	// example: xx.xx.xx
	@Pattern(regexp = "^[0-9]{1,4}\\.[0-9]{1,4}\\.[0-9]{1,4}")
	private String number;

	// If not null or blank, check that contains "-" as first character
	private String qualifier;

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	public String getQualifier() {
		return qualifier;
	}

	public void setQualifier(String qualifier) {
		this.qualifier = qualifier != null && qualifier.trim().isBlank() ? null : qualifier;
	}

}
