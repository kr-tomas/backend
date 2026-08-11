package kr.ai.tomas.exchange.domain.exception;

import kr.ai.tomas.common.exception.GlobalException;

public class ExchangeException extends GlobalException {
	public ExchangeException(final ExchangeErrorCode errorCode) {
		super(errorCode);
	}

	public ExchangeException(final ExchangeErrorCode errorCode, final Throwable cause) {
		super(errorCode);
		initCause(cause);
	}
}
