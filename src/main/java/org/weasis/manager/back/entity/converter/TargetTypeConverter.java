package org.weasis.manager.back.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.weasis.manager.back.enums.TargetType;

/**
 * TargetType Converter: used to store enum in database
 */
@Converter(autoApply = true)
public class TargetTypeConverter implements AttributeConverter<TargetType, String> {

	@Override
	public String convertToDatabaseColumn(TargetType targetType) {
		return targetType.getCode();
	}

	@Override
	public TargetType convertToEntityAttribute(String code) {
		return TargetType.fromCode(code);
	}

}