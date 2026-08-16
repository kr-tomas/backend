package kr.ai.tomas.account.domain.exception;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AccountErrorCode implements GlobalErrorCode {
	ACCOUNT_NOT_FOUND("ACCT00001", "조회할 계좌가 없습니다."),
	VIRTUAL_ACCOUNT_PARENT_INVALID("ACCT00003", "가상 계좌의 실제 증권사 계좌가 올바르지 않습니다."),
	VIRTUAL_ACCOUNT_NUMBER_TOO_LONG("ACCT00004", "가상 계좌 번호는 20자 이하여야 합니다."),
	VIRTUAL_ACCOUNT_VERIFICATION_CHARACTER_INVALID("ACCT00005", "가상 계좌 검증번호를 계산할 수 없는 문자가 포함되어 있습니다."),
	VIRTUAL_ACCOUNT_INSTITUTION_CODE_INVALID("ACCT00006", "가상 계좌 기관코드는 숫자 3자리여야 합니다."),
	VIRTUAL_ACCOUNT_SUBJECT_CODE_INVALID("ACCT00007", "가상 계좌 과목코드는 숫자 2자리여야 합니다."),
	VIRTUAL_ACCOUNT_NUMBER_FORMAT_INVALID("ACCT00008", "가상 계좌 번호 형식이 올바르지 않습니다."),
	VIRTUAL_ACCOUNT_VERIFICATION_FAILED("ACCT00009", "가상 계좌 번호의 검증번호가 올바르지 않습니다."),
	;

	private final String code;
	private final String message;
}
