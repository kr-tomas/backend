package kr.ai.tomas.common.persistence;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DatabaseEncryptionTest {
	private static final String ENCODED_KEY = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";

	@BeforeEach
	void setUp() {
		DatabaseEncryption.configure(ENCODED_KEY);
	}

	@AfterEach
	void tearDown() {
		DatabaseEncryption.configure(ENCODED_KEY);
	}

	@Test
	void 개인정보를_암호화하고_복호화한다() {
		final String encrypted = DatabaseEncryption.encrypt("customer@example.com");

		assertThat(encrypted).doesNotContain("customer@example.com");
		assertThat(DatabaseEncryption.decrypt(encrypted)).isEqualTo("customer@example.com");
	}

	@Test
	void 일반_암호화는_같은_값도_다른_암호문으로_저장한다() {
		assertThat(DatabaseEncryption.encrypt("secret"))
			.isNotEqualTo(DatabaseEncryption.encrypt("secret"));
	}

	@Test
	void 조회용_암호화는_같은_값을_같은_암호문으로_저장하고_복호화한다() {
		final String encrypted = DatabaseEncryption.encryptDeterministic("broker-order-id");

		assertThat(DatabaseEncryption.encryptDeterministic("broker-order-id")).isEqualTo(encrypted);
		assertThat(DatabaseEncryption.decrypt(encrypted)).isEqualTo("broker-order-id");
	}

	@Test
	void 키가_없으면_암호화하지_않는다() {
		DatabaseEncryption.clearConfiguredKey();

		assertThatThrownBy(() -> DatabaseEncryption.encrypt("secret"))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("DATABASE_ENCRYPTION_KEY");
	}

	@Test
	void 올바르지_않은_키는_설정하지_않는다() {
		assertThatThrownBy(() -> DatabaseEncryption.configure("invalid-base64"))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("Base64");
		assertThatThrownBy(() -> DatabaseEncryption.configure("YQ=="))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("32바이트");
	}

	@Test
	void null은_암복호화하지_않는다() {
		assertThat(DatabaseEncryption.encrypt(null)).isNull();
		assertThat(DatabaseEncryption.encryptDeterministic(null)).isNull();
		assertThat(DatabaseEncryption.decrypt(null)).isNull();
	}

	@Test
	void 지원하지_않거나_변조된_암호문은_복호화하지_않는다() {
		final String encrypted = DatabaseEncryption.encrypt("secret");
		final char lastCharacter = encrypted.charAt(encrypted.length() - 1);
		final String tampered = encrypted.substring(0, encrypted.length() - 1)
			+ (lastCharacter == 'A' ? 'B' : 'A');

		assertThatThrownBy(() -> DatabaseEncryption.decrypt("plain-text"))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("복호화");
		assertThatThrownBy(() -> DatabaseEncryption.decrypt(tampered))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("복호화");
	}

	@Test
	void 시스템프로퍼티로_설정된_키도_사용한다() {
		DatabaseEncryption.clearConfiguredKey();
		System.setProperty("tomas.database.encryption-key", ENCODED_KEY);

		try {
			final String encrypted = DatabaseEncryption.encrypt("secret");

			assertThat(DatabaseEncryption.decrypt(encrypted)).isEqualTo("secret");
		} finally {
			System.clearProperty("tomas.database.encryption-key");
		}
	}
}
