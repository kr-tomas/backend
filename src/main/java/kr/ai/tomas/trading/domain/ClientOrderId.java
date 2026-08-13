package kr.ai.tomas.trading.domain;

import java.util.regex.Pattern;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

/** 호출 측이 생성해 전달하는 주문 중복 방지용 멱등키입니다. */
public record ClientOrderId(String value) {
	private static final int MAX_LENGTH = 36;
	private static final Pattern PATTERN = Pattern.compile("[A-Za-z0-9_-]+");

	public ClientOrderId {
		if (value == null || value.isBlank()
			|| value.length() > MAX_LENGTH
			|| !PATTERN.matcher(value).matches()) {
			throw new TradingException(TradingErrorCode.CLIENT_ORDER_ID_INVALID);
		}
	}
}
