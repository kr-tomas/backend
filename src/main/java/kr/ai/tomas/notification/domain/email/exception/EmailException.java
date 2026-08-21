package kr.ai.tomas.notification.domain.email.exception;

import kr.ai.tomas.common.exception.GlobalException;

/** 이메일 도메인 검증과 외부 SMTP 전송 실패를 표현하는 공통 예외입니다. */
public class EmailException extends GlobalException {
	/**
	 * 이메일 오류 코드로 예외를 생성합니다.
	 *
	 * @param errorCode 이메일 오류 코드
	 */
	public EmailException(final EmailErrorCode errorCode) {
		super(errorCode);
	}

	/**
	 * 이메일 오류 코드와 원인 예외로 예외를 생성합니다.
	 *
	 * @param errorCode 이메일 오류 코드
	 * @param cause 원인이 된 예외
	 */
	public EmailException(final EmailErrorCode errorCode, final Throwable cause) {
		super(errorCode);
		initCause(cause);
	}
}
