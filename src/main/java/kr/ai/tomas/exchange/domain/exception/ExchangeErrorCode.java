package kr.ai.tomas.exchange.domain.exception;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExchangeErrorCode implements GlobalErrorCode {
	EXCHANGE_RATE_RESPONSE_INVALID("EXCH00001", "환율 조회 응답이 올바르지 않습니다."),
	EXCHANGE_RATE_LOOKUP_FAILED("EXCH00002", "환율을 조회하지 못했습니다.");

	private final String code;
	private final String message;
}
