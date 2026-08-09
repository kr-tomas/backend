package kr.ai.tomas.trading.domain.type;

import java.util.Locale;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

public record Broker(
	String code
) {
	public static final Broker TOSS = new Broker("TOSS");

	/**
	 * 브로커 코드를 대문자로 정규화하여 브로커를 생성합니다.
	 *
	 * @param code 브로커 코드
	 * @return 정규화된 브로커
	 * @throws TradingException 지원하지 않는 브로커 코드인 경우
	 */
	public static Broker from(final String code) {
		if (code == null || code.isBlank()) {
			throw new TradingException(TradingErrorCode.UNSUPPORTED_BROKER);
		}

		String normalizedCode = code.trim().toUpperCase(Locale.ROOT);
		if (!TOSS.code().equals(normalizedCode)) {
			throw new TradingException(TradingErrorCode.UNSUPPORTED_BROKER);
		}
		return TOSS;
	}
}
