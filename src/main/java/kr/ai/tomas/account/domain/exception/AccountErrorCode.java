package kr.ai.tomas.account.domain.exception;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AccountErrorCode implements GlobalErrorCode {
	ACCOUNT_NOT_FOUND("ACCT00001", "조회할 계좌가 없습니다."),
	BROKERAGE_ACCOUNT_REQUIRED("ACCT00002", "가상 계좌에는 실제 증권사 계좌가 필요합니다."),
	VIRTUAL_ACCOUNT_PARENT_INVALID("ACCT00003", "가상 계좌의 실제 증권사 계좌가 올바르지 않습니다.");

	private final String code;
	private final String message;
}
