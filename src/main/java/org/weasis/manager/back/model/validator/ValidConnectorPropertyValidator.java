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
import org.weasis.manager.back.enums.ConnectorType;
import org.weasis.manager.back.model.property.ConnectorProperty;

import java.util.Objects;

/**
 * ValidConnectorPropertyValidator: used to check valid connector properties configuration
 */
public class ValidConnectorPropertyValidator implements ConstraintValidator<ValidConnectorProperty, ConnectorProperty> {

	@Override
	public boolean isValid(ConnectorProperty connector, ConstraintValidatorContext constraintValidatorContext) {
		// Check wado url: use to retrieve the image from the viewer
		if (connector.getWado().getUrl() == null || connector.getWado().getUrl().isBlank()) {
			return false;
		}

		// Case database configuration
		if (Objects.equals(connector.getType(), ConnectorType.DB) && connector.getDbConnector() != null
				&& connector.getDbConnector().getDriver() != null && !connector.getDbConnector().getDriver().isBlank()
				&& connector.getDbConnector().getUri() != null && !connector.getDbConnector().getUri().isBlank()
				&& connector.getDbConnector().getUser() != null && !connector.getDbConnector().getUser().isBlank()
				&& connector.getDbConnector().getPassword() != null
				&& !connector.getDbConnector().getPassword().isBlank() && connector.getDbConnector().getQuery() != null
				&& connector.getDbConnector().getQuery().getSelect() != null
				&& !connector.getDbConnector().getQuery().getSelect().isBlank()
				&& connector.getDbConnector().getQuery().getAccessionNumberColumn() != null
				&& !connector.getDbConnector().getQuery().getAccessionNumberColumn().isBlank()
				&& connector.getDbConnector().getQuery().getPatientIdColumn() != null
				&& !connector.getDbConnector().getQuery().getPatientIdColumn().isBlank()
				&& connector.getDbConnector().getQuery().getStudyInstanceUidColumn() != null
				&& !connector.getDbConnector().getQuery().getStudyInstanceUidColumn().isBlank()
				&& connector.getDbConnector().getQuery().getSerieInstanceUidColumn() != null
				&& !connector.getDbConnector().getQuery().getSerieInstanceUidColumn().isBlank()
				&& connector.getDbConnector().getQuery().getSopInstanceUidColumn() != null
				&& !connector.getDbConnector().getQuery().getSopInstanceUidColumn().isBlank()) {
			return true;
		}
		else {
			// Case dicom configuration
			return Objects.equals(connector.getType(), ConnectorType.DICOM) && connector.getDicomConnector() != null
					&& connector.getDicomConnector().getAet() != null
					&& !connector.getDicomConnector().getAet().isBlank()
					&& connector.getDicomConnector().getHost() != null
					&& !connector.getDicomConnector().getHost().isBlank()
					&& connector.getDicomConnector().getPort() != 0
					&& connector.getDicomConnector().getCallingAet() != null
					&& !connector.getDicomConnector().getCallingAet().isBlank();
		}
	}

}
