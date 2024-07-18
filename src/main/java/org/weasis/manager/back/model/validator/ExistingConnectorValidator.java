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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.weasis.manager.back.config.properties.ConnectorConfigurationProperties;
import org.weasis.manager.back.model.SearchCriteria;

/**
 * ExistingConnectorValidator: used to check that archives correspond to existing
 * connector ids
 */
@Component
public class ExistingConnectorValidator implements ConstraintValidator<ExistingConnector, SearchCriteria> {

	private final ConnectorConfigurationProperties connectorConfigurationProperties;

	@Autowired
	public ExistingConnectorValidator(ConnectorConfigurationProperties connectorConfigurationProperties) {
		this.connectorConfigurationProperties = connectorConfigurationProperties;
	}

	@Override
	public boolean isValid(SearchCriteria searchCriteria, ConstraintValidatorContext constraintValidatorContext) {
		return searchCriteria.getArchive() == null || searchCriteria.getArchive().isEmpty()
				|| searchCriteria.getArchive().stream().allMatch(this.connectorConfigurationProperties::containsConnectorId);
	}

}
