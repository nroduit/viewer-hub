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

import java.util.Objects;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import org.weasis.manager.back.constant.IHERequestParameter;
import org.weasis.manager.back.model.WeasisIHESearchCriteria;

/**
 * IHERequiredParameterValidator: used to check required search parameters depending on
 * the requestType provided
 */
public class IHERequiredParameterValidator
		implements ConstraintValidator<IHERequiredParameter, WeasisIHESearchCriteria> {

	@Override
	public boolean isValid(WeasisIHESearchCriteria weasisIHESearchCriteria,
			ConstraintValidatorContext constraintValidatorContext) {
		// case request Patient
		if (Objects.equals(IHERequestParameter.REQUEST_TYPE_PATIENT, weasisIHESearchCriteria.getRequestType())
				&& weasisIHESearchCriteria.getPatientID() != null
				&& !weasisIHESearchCriteria.getPatientID().isBlank()) {
			return true;
		}
		// case request Study
		else {
			return Objects.equals(IHERequestParameter.REQUEST_TYPE_STUDY, weasisIHESearchCriteria.getRequestType())
					&& (weasisIHESearchCriteria.getStudyUID().size() > 0
							&& weasisIHESearchCriteria.getAccessionNumber().size() == 0
							|| weasisIHESearchCriteria.getStudyUID().size() == 0
									&& weasisIHESearchCriteria.getAccessionNumber().size() > 0);
		}
	}

}
