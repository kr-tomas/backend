package kr.ai.tomas.account.domain.exception;

import kr.ai.tomas.common.exception.GlobalException;

public class AccountException extends GlobalException {
	public AccountException(final AccountErrorCode errorCode) {
		super(errorCode);
	}
}
