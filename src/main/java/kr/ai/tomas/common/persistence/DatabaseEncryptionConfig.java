package kr.ai.tomas.common.persistence;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/** 애플리케이션 데이터베이스 암호화 키를 공통 암호화 유틸리티에 설정합니다. */
@Configuration
public class DatabaseEncryptionConfig {
	/**
	 * 환경변수로 전달된 암호화 키를 공통 암호화 유틸리티에 설정합니다.
	 *
	 * @param encodedKey Base64로 인코딩된 32바이트 암호화 키
	 */
	public DatabaseEncryptionConfig(@Value("${database.encryption-key}") final String encodedKey) {
		DatabaseEncryption.configure(encodedKey);
	}
}
