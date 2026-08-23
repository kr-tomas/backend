package kr.ai.tomas.trading.domain.type;

/** 종목 정보 조회에 사용하는 거래소 단위 마켓입니다. */
public enum StockMarket {
	KOSPI(Market.KR),
	KOSDAQ(Market.KR),
	NYSE(Market.US),
	NASDAQ(Market.US),
	AMEX(Market.US),
	KR_ETC(Market.KR),
	US_ETC(Market.US);

	private final Market market;

	StockMarket(final Market market) {
		this.market = market;
	}

	/**
	 * 거래소가 속한 국가 단위 시장을 반환합니다.
	 *
	 * @return 국가 단위 시장
	 */
	public Market market() {
		return market;
	}
}
