package kr.ai.tomas.trading.domain.type;

/** 투자 유의 종목 지정 유형입니다. */
public enum StockWarningType {
	LIQUIDATION_TRADING,
	OVERHEATED,
	INVESTMENT_WARNING,
	INVESTMENT_RISK,
	VI_STATIC,
	VI_DYNAMIC,
	VI_STATIC_AND_DYNAMIC,
	STOCK_WARRANTS
}
