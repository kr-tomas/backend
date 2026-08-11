package kr.ai.tomas.email.domain.exception;

import kr.ai.tomas.common.exception.GlobalException;

public class EmailException extends GlobalException {
	public EmailException(final EmailErrorCode errorCode) {
		super(errorCode);
	}

	public EmailException(final EmailErrorCode errorCode, final Throwable cause) {
		super(errorCode);
		initCause(cause);
	}
}
