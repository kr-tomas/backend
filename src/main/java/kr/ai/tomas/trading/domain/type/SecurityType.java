package kr.ai.tomas.trading.domain.type;

/** 토스증권이 분류하는 증권 종류입니다. */
public enum SecurityType {
	STOCK,
	FOREIGN_STOCK,
	DEPOSITARY_RECEIPT,
	INFRASTRUCTURE_FUND,
	REIT,
	ETF,
	FOREIGN_ETF,
	ETN,
	STOCK_WARRANTS
}
