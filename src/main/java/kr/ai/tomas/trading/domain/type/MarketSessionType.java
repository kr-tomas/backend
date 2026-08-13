package kr.ai.tomas.trading.domain.type;

/**
 * 하루 안에서 구분되는 시장 거래 세션입니다.
 *
 * <p>선언 순서는 하루의 시간 순서와 같습니다. 데이마켓은 해외 시장에만 존재합니다.
 */
public enum MarketSessionType {
	DAY_MARKET,
	PRE_MARKET,
	REGULAR_MARKET,
	AFTER_MARKET
}
