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
import org.apache.commons.lang3.StringUtils;
import org.weasis.manager.back.enums.ConnectorType;
import org.weasis.manager.back.model.property.ConnectorProperty;

import java.util.Objects;

/**
 * ValidConnectorPropertyValidator: used to check valid connector properties configuration
 */
public class ValidConnectorPropertyValidator implements ConstraintValidator<ValidConnectorProperty, ConnectorProperty> {

	@Override
	public boolean isValid(ConnectorProperty connector, ConstraintValidatorContext constraintValidatorContext) {
		// Check wado: use to retrieve the image from the viewer
		// Both basic and oauth2 authorization are currently mandatory
		if (StringUtils.isBlank(connector.getWado().getUrl()) ||
				connector.getWado().getBasicAuthentication() == null ||
				StringUtils.isBlank(connector.getWado().getBasicAuthentication().getUrl())) {
			return false;
		}

		// Case database configuration
		if (Objects.equals(connector.getType(), ConnectorType.DB) && connector.getDbConnector() != null
				&& StringUtils.isNotBlank(connector.getDbConnector().getDriver())
				&& StringUtils.isNotBlank(connector.getDbConnector().getUri())
				&& StringUtils.isNotBlank(connector.getDbConnector().getUser())
				&& StringUtils.isNotBlank(connector.getDbConnector().getPassword())
				&& connector.getDbConnector().getQuery() != null
				&& StringUtils.isNotBlank(connector.getDbConnector().getQuery().getSelect())
				&& StringUtils.isNotBlank(connector.getDbConnector().getQuery().getAccessionNumberColumn())
				&& StringUtils.isNotBlank(connector.getDbConnector().getQuery().getPatientIdColumn())
				&& StringUtils.isNotBlank(connector.getDbConnector().getQuery().getStudyInstanceUidColumn())
				&& StringUtils.isNotBlank(connector.getDbConnector().getQuery().getSerieInstanceUidColumn())
				&& StringUtils.isNotBlank(connector.getDbConnector().getQuery().getSopInstanceUidColumn())) {
			return true;
		}
		else {
			// Case dicom configuration
			return Objects.equals(connector.getType(), ConnectorType.DICOM) && connector.getDicomConnector() != null
					&& StringUtils.isNotBlank(connector.getDicomConnector().getAet())
					&& StringUtils.isNotBlank(connector.getDicomConnector().getHost())
					&& connector.getDicomConnector().getPort() != 0
					&& StringUtils.isNotBlank(connector.getDicomConnector().getCallingAet());
		}
	}

}
