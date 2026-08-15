package kr.ai.tomas.common.persistence;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EncryptedStringConverterTest {
	private final EncryptedStringConverter encryptedConverter = new EncryptedStringConverter();
	private final SearchableEncryptedStringConverter searchableConverter =
		new SearchableEncryptedStringConverter();

	@BeforeEach
	void setUp() {
		DatabaseEncryption.configure("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=");
	}

	@Test
	void 일반_문자열을_DB_저장시_암호화하고_조회시_복호화한다() {
		final String encrypted = encryptedConverter.convertToDatabaseColumn("account-name");

		assertThat(encrypted).isNotEqualTo("account-name");
		assertThat(encryptedConverter.convertToEntityAttribute(encrypted)).isEqualTo("account-name");
	}

	@Test
	void 조회용_문자열을_DB_저장시_동일한_암호문으로_변환한다() {
		final String encrypted = searchableConverter.convertToDatabaseColumn("broker-order-id");

		assertThat(searchableConverter.convertToDatabaseColumn("broker-order-id")).isEqualTo(encrypted);
		assertThat(searchableConverter.convertToEntityAttribute(encrypted)).isEqualTo("broker-order-id");
	}
}
