package kr.ai.tomas.common.retry.exception;

import kr.ai.tomas.common.exception.GlobalException;

public class RetryException extends GlobalException {
	/** 재시도 오류 코드와 원인 예외로 예외를 생성합니다. */
	public RetryException(final RetryErrorCode errorCode, final Throwable cause) {
		super(errorCode);
		initCause(cause);
	}

	/** 재시도 오류 코드로 예외를 생성합니다. */
	public RetryException(final RetryErrorCode errorCode) {
		super(errorCode);
	}
}
