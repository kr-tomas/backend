package kr.ai.tomas.trading.domain.type;

/**
 * 특정 시각의 시장 운영 상태입니다.
 *
 * <p>{@link #HOLIDAY}는 기준 일자 전체가 휴장인 경우, {@link #CLOSED}는 영업일이지만 거래 세션 밖인 경우입니다.
 */
public enum MarketStatus {
	DAY_MARKET,
	PRE_MARKET,
	REGULAR_MARKET,
	AFTER_MARKET,
	CLOSED,
	HOLIDAY;

	/**
	 * 거래 세션을 같은 이름의 시장 상태로 변환합니다.
	 *
	 * @param sessionType 진행 중인 거래 세션
	 * @return 거래 세션에 대응하는 시장 상태
	 */
	public static MarketStatus from(final MarketSessionType sessionType) {
		return valueOf(sessionType.name());
	}

	/**
	 * 이 상태에서 주문을 접수할 수 있는지 판단합니다.
	 *
	 * @return 거래 세션이 진행 중이면 {@code true}
	 */
	public boolean tradable() {
		return this != CLOSED && this != HOLIDAY;
	}
}
