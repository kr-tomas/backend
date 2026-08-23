package kr.ai.tomas.customer.domain.exception;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CustomerErrorCode implements GlobalErrorCode {
	CUSTOMER_NOT_FOUND("CUST00001", "조회할 고객이 없습니다."),
	BROKER_CREDENTIAL_NOT_FOUND("CUST00002", "등록된 증권사 인증정보가 없습니다."),
	LLM_SETTING_NOT_FOUND("CUST00003", "등록된 LLM 설정이 없습니다."),
	AUTO_TRADING_SETTING_NOT_FOUND("CUST00004", "등록된 자동매매 설정이 없습니다.");

	private final String code;
	private final String message;
}
