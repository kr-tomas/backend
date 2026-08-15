package kr.ai.tomas.common.persistence;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** 문자열 개인정보를 비결정적 AES-GCM 암호문으로 저장합니다. */
@Converter
public class EncryptedStringConverter implements AttributeConverter<String, String> {
	/** {@inheritDoc} */
	@Override
	public String convertToDatabaseColumn(final String attribute) {
		return DatabaseEncryption.encrypt(attribute);
	}

	/** {@inheritDoc} */
	@Override
	public String convertToEntityAttribute(final String databaseValue) {
		return DatabaseEncryption.decrypt(databaseValue);
	}
}
