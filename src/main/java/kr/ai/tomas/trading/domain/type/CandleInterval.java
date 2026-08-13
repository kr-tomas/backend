package kr.ai.tomas.trading.domain.type;

import java.util.Arrays;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

/** 토스증권이 지원하는 캔들 봉 단위입니다. */
public enum CandleInterval {
	MINUTE("1m"),
	DAY("1d");

	private final String code;

	CandleInterval(final String code) {
		this.code = code;
	}

	public static CandleInterval from(final String code) {
		return Arrays.stream(values())
			.filter(interval -> interval.code.equals(code))
			.findFirst()
			.orElseThrow(() -> new TradingException(TradingErrorCode.UNSUPPORTED_CANDLE_INTERVAL));
	}

	public String code() {
		return code;
	}
}
