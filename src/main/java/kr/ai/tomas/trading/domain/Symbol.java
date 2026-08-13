package kr.ai.tomas.trading.domain;

import java.util.Locale;
import java.util.regex.Pattern;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

/** 국내·미국 주식 조회에 사용하는 종목 심볼입니다. */
public record Symbol(String value) {
	private static final int MAX_LENGTH = 6;
	private static final Pattern PATTERN = Pattern.compile("[A-Z0-9.-]+");

	public Symbol {
		if (value == null) {
			throw new TradingException(TradingErrorCode.UNSUPPORTED_SYMBOL);
		}
		value = value.trim().toUpperCase(Locale.ROOT);
		if (value.length() > MAX_LENGTH || !PATTERN.matcher(value).matches()) {
			throw new TradingException(TradingErrorCode.UNSUPPORTED_SYMBOL);
		}
	}
}
