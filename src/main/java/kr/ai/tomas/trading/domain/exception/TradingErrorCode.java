package kr.ai.tomas.trading.domain.exception;

import kr.ai.tomas.common.execption.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum TradingErrorCode implements GlobalErrorCode {
	UNSUPPORTED_BROKER("BROK00001", "지원하지 않는 증권사 코드입니다.");

	private final String code;
	private final String message;
}
