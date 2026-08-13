package kr.ai.tomas.trading.domain.type;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.Locale;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

/**
 * 운영 정보를 조회할 수 있는 주식 시장입니다.
 *
 * <p>현지 시간대는 {@link ZoneId}로 보관하므로 서머타임은 표준 시간대 규칙을 그대로 따릅니다.
 */
public enum Market {
	KR("KR", "Asia/Seoul"),
	US("US", "America/New_York");

	private final String country;
	private final String zoneId;

	Market(final String country, final String zoneId) {
		this.country = country;
		this.zoneId = zoneId;
	}

	/**
	 * 시장 코드를 대문자로 정규화하여 시장을 찾습니다.
	 *
	 * @param code 시장 코드
	 * @return 정규화된 시장
	 * @throws TradingException 지원하지 않는 시장 코드인 경우
	 */
	public static Market from(final String code) {
		if (code == null || code.isBlank()) {
			throw new TradingException(TradingErrorCode.UNSUPPORTED_MARKET);
		}

		final String normalizedCode = code.trim().toUpperCase(Locale.ROOT);
		return Arrays.stream(values())
			.filter(market -> market.name().equals(normalizedCode))
			.findFirst()
			.orElseThrow(() -> new TradingException(TradingErrorCode.UNSUPPORTED_MARKET));
	}

	/**
	 * 시장 코드를 반환합니다.
	 *
	 * @return 시장 코드
	 */
	public String code() {
		return name();
	}

	/**
	 * 시장이 속한 국가 코드를 반환합니다.
	 *
	 * @return 국가 코드
	 */
	public String country() {
		return country;
	}

	/**
	 * 시장의 현지 시간대를 반환합니다.
	 *
	 * @return 현지 시간대
	 */
	public ZoneId zoneId() {
		return ZoneId.of(zoneId);
	}
}
