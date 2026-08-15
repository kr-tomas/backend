package kr.ai.tomas.common.persistence;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;

import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
import org.jasypt.exceptions.EncryptionOperationNotPossibleException;
import org.jasypt.iv.IvGenerator;
import org.jasypt.iv.RandomIvGenerator;
import org.jasypt.salt.RandomSaltGenerator;
import org.jasypt.salt.SaltGenerator;

/** 데이터베이스 개인정보를 검증된 라이브러리(Jasypt PBE-AES256)로 암복호화합니다. */
public final class DatabaseEncryption {
	private static final String KEY_PROPERTY = "tomas.database.encryption-key";
	private static final String KEY_ENVIRONMENT = "DATABASE_ENCRYPTION_KEY";
	private static final String ALGORITHM = "PBEWITHHMACSHA512ANDAES_256";
	private static final int KEY_LENGTH = 32;
	private static final IvGenerator FIXED_IV = new FixedIvGenerator();
	private static final SaltGenerator FIXED_SALT = new FixedSaltGenerator();
	private static volatile String configuredKey;

	private DatabaseEncryption() {
	}

	/** 애플리케이션 환경에서 데이터베이스 암호화 키를 설정합니다. */
	public static synchronized void configure(final String encodedKey) {
		validateKey(encodedKey);
		configuredKey = encodedKey;
	}

	/** 매번 다른 암호문이 되도록 값을 암호화합니다. */
	public static String encrypt(final String value) {
		return value == null ? null : encryptor(new RandomIvGenerator(), new RandomSaltGenerator()).encrypt(value);
	}

	/** 동일 평문이 동일 암호문이 되도록 조회 가능한 값을 암호화합니다. */
	public static String encryptDeterministic(final String value) {
		return value == null ? null : encryptor(FIXED_IV, FIXED_SALT).encrypt(value);
	}

	/** 암호화된 데이터베이스 값을 평문으로 복호화합니다. */
	public static String decrypt(final String encrypted) {
		if (encrypted == null) {
			return null;
		}
		try {
			return encryptor(new RandomIvGenerator(), new RandomSaltGenerator()).decrypt(encrypted);
		} catch (EncryptionOperationNotPossibleException exception) {
			throw new IllegalStateException("데이터베이스 개인정보 복호화에 실패했습니다.", exception);
		}
	}

	private static StandardPBEStringEncryptor encryptor(final IvGenerator ivGenerator,
		final SaltGenerator saltGenerator) {
		final StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
		encryptor.setPassword(key());
		encryptor.setAlgorithm(ALGORITHM);
		encryptor.setIvGenerator(ivGenerator);
		encryptor.setSaltGenerator(saltGenerator);
		return encryptor;
	}

	private static String key() {
		if (configuredKey != null) {
			return configuredKey;
		}
		final String configured = System.getProperty(KEY_PROPERTY, System.getenv(KEY_ENVIRONMENT));
		validateKey(configured);
		return configured;
	}

	static synchronized void clearConfiguredKey() {
		configuredKey = null;
	}

	private static void validateKey(final String configured) {
		if (configured == null || configured.isBlank()) {
			throw new IllegalStateException("DATABASE_ENCRYPTION_KEY가 설정되지 않았습니다.");
		}
		try {
			if (Base64.getDecoder().decode(configured).length != KEY_LENGTH) {
				throw new IllegalStateException("DATABASE_ENCRYPTION_KEY는 Base64 인코딩된 32바이트여야 합니다.");
			}
		} catch (IllegalArgumentException exception) {
			throw new IllegalStateException("DATABASE_ENCRYPTION_KEY는 올바른 Base64 값이어야 합니다.", exception);
		}
	}

	/** 검색 가능한 필드가 항상 같은 암호문이 되도록 고정된 초기화 벡터를 반환합니다. */
	private static final class FixedIvGenerator implements IvGenerator {
		private static final byte[] IV = new byte[16];

		@Override
		public byte[] generateIv(final int lengthBytes) {
			return Arrays.copyOf(IV, lengthBytes);
		}

		@Override
		public boolean includePlainIvInEncryptionResults() {
			return true;
		}
	}

	/** 검색 가능한 필드가 항상 같은 암호문이 되도록 고정된 salt를 반환합니다. */
	private static final class FixedSaltGenerator implements SaltGenerator {
		private static final byte[] SALT = "tomas-search-16b".getBytes(StandardCharsets.UTF_8);

		@Override
		public byte[] generateSalt(final int lengthBytes) {
			return Arrays.copyOf(SALT, lengthBytes);
		}

		@Override
		public boolean includePlainSaltInEncryptionResults() {
			return true;
		}
	}
}
