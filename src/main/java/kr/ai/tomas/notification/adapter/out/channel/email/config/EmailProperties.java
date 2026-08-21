package kr.ai.tomas.notification.adapter.out.channel.email.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * notification.email 설정 영역에서 바인딩하는 SMTP 및 발신자 설정입니다.
 *
 * @param host SMTP 서버 호스트
 * @param port SMTP 서버 포트
 * @param username SMTP 인증 사용자 이름
 * @param password SMTP 인증 비밀번호
 * @param senderAddress 발신 이메일 주소
 * @param senderName 발신자 표시 이름
 * @param auth SMTP 인증 사용 여부
 * @param startTls STARTTLS 사용 여부
 * @param connectionTimeoutMillis SMTP 연결 제한 시간
 * @param readTimeoutMillis SMTP 응답 읽기 제한 시간
 * @param writeTimeoutMillis SMTP 데이터 전송 제한 시간
 */
@ConfigurationProperties(prefix = "notification.email")
public record EmailProperties(
	String host,
	int port,
	String username,
	String password,
	String senderAddress,
	String senderName,
	boolean auth,
	boolean startTls,
	int connectionTimeoutMillis,
	int readTimeoutMillis,
	int writeTimeoutMillis
) {
}
