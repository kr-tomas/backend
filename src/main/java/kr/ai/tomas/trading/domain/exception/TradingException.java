package kr.ai.tomas.trading.domain.exception;

import kr.ai.tomas.common.exception.GlobalException;
import lombok.Getter;

/** 트레이딩 도메인 검증과 증권사 외부 연동 실패를 표현하는 공통 예외입니다. */
@Getter
public class TradingException extends GlobalException {
	/**
	 * 트레이딩 오류 코드로 예외를 생성합니다.
	 *
	 * @param tradingErrorCode 트레이딩 오류 코드
	 */
	public TradingException(final TradingErrorCode tradingErrorCode) {
		super(tradingErrorCode);
	}

	/**
	 * 트레이딩 오류 코드와 원인 예외로 예외를 생성합니다.
	 *
	 * @param tradingErrorCode 트레이딩 오류 코드
	 * @param cause 원인이 된 예외
	 */
	public TradingException(final TradingErrorCode tradingErrorCode, final Throwable cause) {
		super(tradingErrorCode);
		initCause(cause);
	}
}
