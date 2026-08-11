package kr.ai.tomas.trading.domain.exception;

import kr.ai.tomas.common.exception.GlobalException;
import lombok.Getter;

@Getter
public class TradingException extends GlobalException {
	public TradingException(TradingErrorCode tradingErrorCode) {
		super(tradingErrorCode);
	}
}