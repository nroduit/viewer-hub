/*
 * Copyright 2014-2021 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.weasis.manager.back.model.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.weasis.manager.back.config.properties.WeasisPackageDefaultConfigurationProperties;
import org.weasis.manager.back.util.StringUtil;

import java.util.Objects;

/**
 * ValidQualifierPropertyValidator: used to check valid qualifier in properties
 */
public class ValidQualifierPropertyValidator
		implements ConstraintValidator<ValidQualifierProperty, WeasisPackageDefaultConfigurationProperties> {

	@Override
	public boolean isValid(WeasisPackageDefaultConfigurationProperties weasisPackageVersionDefaultConfigurationProperty,
			ConstraintValidatorContext constraintValidatorContext) {
		String qualifier = weasisPackageVersionDefaultConfigurationProperty.getQualifier();
		// If not null, check that qualifier contains "-" as first character and size > 2
		return qualifier == null
				|| (qualifier.length() >= 2 && Objects.equals(qualifier.substring(0, 1), StringUtil.HYPHEN));
	}

}
