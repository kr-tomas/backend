package kr.ai.tomas.common.persistence;

import java.util.UUID;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** UUID와 하이픈 없는 32자리 데이터베이스 문자열을 상호 변환합니다. */
@Converter
public class UuidWithoutHyphenConverter implements AttributeConverter<UUID, String> {
	private static final int COMPACT_UUID_LENGTH = 32;

	@Override
	public String convertToDatabaseColumn(final UUID attribute) {
		return attribute == null ? null : attribute.toString().replace("-", "");
	}

	@Override
	public UUID convertToEntityAttribute(final String databaseValue) {
		if (databaseValue == null) {
			return null;
		}
		if (databaseValue.length() != COMPACT_UUID_LENGTH) {
			throw new IllegalArgumentException("DB UUID는 하이픈 없는 32자리여야 합니다.");
		}
		return UUID.fromString("%s-%s-%s-%s-%s".formatted(
			databaseValue.substring(0, 8),
			databaseValue.substring(8, 12),
			databaseValue.substring(12, 16),
			databaseValue.substring(16, 20),
			databaseValue.substring(20)
		));
	}
}
