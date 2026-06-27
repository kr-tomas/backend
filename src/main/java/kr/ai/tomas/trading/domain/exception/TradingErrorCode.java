package kr.ai.tomas.trading.domain.exception;

import kr.ai.tomas.common.execption.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum TradingErrorCode implements GlobalErrorCode {
	;

	private final String code;
	private final String message;
}
