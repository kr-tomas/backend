package kr.ai.tomas.common.persistence;

import java.util.UUID;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** UUID와 하이픈 없는 32자리 데이터베이스 문자열을 상호 변환합니다. */
@Converter
public class UuidWithoutHyphenConverter implements AttributeConverter<UUID, String> {
	@Override
	public String convertToDatabaseColumn(final UUID attribute) {
		return CompactUuid.compact(attribute);
	}

	@Override
	public UUID convertToEntityAttribute(final String databaseValue) {
		return CompactUuid.hyphenate(databaseValue);
	}
}
