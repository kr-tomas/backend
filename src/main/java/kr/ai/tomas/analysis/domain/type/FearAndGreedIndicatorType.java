package kr.ai.tomas.analysis.domain.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FearAndGreedIndicatorType {
	/** S&amp;P 500과 125일 이동평균을 비교하는 시장 모멘텀 지표입니다. */
	MARKET_MOMENTUM_SP500(
		"Market Momentum S&P500",
		"시장 모멘텀 S&P500",
		"S&P 500의 현재 지수와 125일 이동평균을 비교합니다. "
			+ "현재 지수가 이동평균보다 높으면 탐욕, 낮으면 공포로 해석합니다."
	),
	/** NYSE의 52주 신고가와 신저가 종목 수를 비교하는 주가 강도 지표입니다. */
	STOCK_PRICE_STRENGTH(
		"Stock Price Strength",
		"주식가격강도",
		"NYSE의 52주 신고가 종목 수와 신저가 종목 수를 비교합니다. "
			+ "신고가 종목이 많으면 탐욕, 신저가 종목이 많으면 공포로 해석합니다."
	),
	/** NYSE 상승·하락 종목의 거래량을 비교하는 시장 확산 지표입니다. */
	STOCK_PRICE_BREADTH(
		"Stock Price Breadth",
		"주가확산도",
		"NYSE 상승 종목과 하락 종목의 거래량을 비교합니다. "
			+ "상승 종목 거래량이 많으면 탐욕, 하락 종목 거래량이 많으면 공포로 해석합니다."
	),
	/** Put/Call 비율을 통해 투자자의 기대와 불안을 나타내는 옵션 지표입니다. */
	PUT_CALL_OPTIONS(
		"Put Call Options",
		"풋앤콜옵션",
		"5일 평균 Put/Call 비율로 투자자 심리를 측정합니다. "
			+ "Put 옵션 비율이 높으면 공포, Call 옵션 비율이 높으면 탐욕으로 해석합니다."
	),
	/** VIX를 통해 시장의 예상 변동성을 나타내는 지표입니다. */
	MARKET_VOLATILITY_VIX(
		"Market Volatility Vix",
		"시장 모멘텀",
		"시카고옵션거래소 변동성 지수인 VIX를 이용해 시장의 불확실성과 위험 수준을 측정합니다. "
			+ "VIX가 높으면 공포, 낮으면 시장 안정과 탐욕으로 해석합니다."
	),
	/** VIX와 50일 이동평균을 비교하는 시장 변동성 지표입니다. */
	MARKET_VOLATILITY_VIX_50(
		"Market Volatility Vix 50",
		"시장 모멘텀 50",
		"VIX와 50일 이동평균을 비교합니다. "
			+ "VIX가 이동평균보다 높으면 변동성이 큰 공포 상태, 낮으면 안정적인 탐욕 상태로 해석합니다."
	),
	/** 최근 20일 주식과 국채 수익률을 비교하는 안전자산 수요 지표입니다. */
	SAFE_HAVEN_DEMAND(
		"Safe Haven Demand",
		"안전채권수요",
		"최근 20거래일의 주식과 국채 수익률 차이를 비교합니다. "
			+ "주식 수익률이 높으면 탐욕, 국채 수익률이 높으면 공포로 해석합니다."
	),
	/** 고위험 채권의 금리 스프레드로 위험자산 선호도를 나타내는 지표입니다. */
	JUNK_BOND_DEMAND(
		"Junk Bond Demand",
		"정크본드수요",
		"정크본드와 안전한 회사채의 금리 차이인 스프레드를 분석합니다. "
			+ "스프레드가 작으면 탐욕, 크면 공포로 해석합니다."
	);

	private final String enName;
	private final String krName;
	private final String description;
}
