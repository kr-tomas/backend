package kr.ai.tomas.customer.domain.exception;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CustomerErrorCode implements GlobalErrorCode {
	CUSTOMER_NOT_FOUND("CUST00001", "조회할 고객이 없습니다.");

	private final String code;
	private final String message;
}
