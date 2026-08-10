package kr.ai.tomas.analysis.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import kr.ai.tomas.analysis.domain.type.FearAndGreedIndicatorType;
import kr.ai.tomas.analysis.domain.type.MarketSentiment;

public record FearAndGreedIndex(
	BigDecimal score,
	MarketSentiment sentiment,
	OffsetDateTime measuredAt,
	BigDecimal previousClose,
	BigDecimal previousOneWeek,
	BigDecimal previousOneMonth,
	BigDecimal previousOneYear,
	Indicator marketMomentumSP500,
	Indicator stockPriceStrength,
	Indicator stockPriceBreadth,
	Indicator putCallOptions,
	Indicator marketVolatilityVix,
	Indicator marketVolatilityVix50,
	Indicator safeHavenDemand,
	Indicator junkBondDemand
) {
	public record Indicator(
		FearAndGreedIndicatorType type,
		String description,
		BigDecimal score,
		MarketSentiment sentiment
	) {
	}
}
