package kr.ai.tomas.common.persistence;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** 동등 조건 조회가 필요한 문자열 개인정보를 결정적 AES-GCM 암호문으로 저장합니다. */
@Converter
public class SearchableEncryptedStringConverter implements AttributeConverter<String, String> {
	/** {@inheritDoc} */
	@Override
	public String convertToDatabaseColumn(final String attribute) {
		return DatabaseEncryption.encryptDeterministic(attribute);
	}

	/** {@inheritDoc} */
	@Override
	public String convertToEntityAttribute(final String databaseValue) {
		return DatabaseEncryption.decrypt(databaseValue);
	}
}
