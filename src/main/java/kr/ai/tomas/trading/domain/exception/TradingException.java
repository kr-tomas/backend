package kr.ai.tomas.trading.domain.exception;

import kr.ai.tomas.common.execption.GlobalErrorCode;
import kr.ai.tomas.common.execption.GlobalException;
import lombok.Getter;

@Getter
public class TradingException extends GlobalException {
	public TradingException(GlobalErrorCode globalErrorCode) {
		super(globalErrorCode);
	}
}