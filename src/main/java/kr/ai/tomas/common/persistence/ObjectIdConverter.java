package kr.ai.tomas.common.persistence;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** {@link ObjectId}와 데이터베이스 문자열 컬럼을 상호 변환합니다. */
@Converter
public class ObjectIdConverter implements AttributeConverter<ObjectId, String> {
	@Override
	public String convertToDatabaseColumn(final ObjectId attribute) {
		return attribute == null ? null : attribute.value();
	}

	@Override
	public ObjectId convertToEntityAttribute(final String databaseValue) {
		return databaseValue == null ? null : ObjectId.of(databaseValue);
	}
}
