package kr.ai.tomas.customer.domain.exception;

import kr.ai.tomas.common.exception.GlobalException;

public class CustomerException extends GlobalException {
	public CustomerException(final CustomerErrorCode errorCode) {
		super(errorCode);
	}
}
