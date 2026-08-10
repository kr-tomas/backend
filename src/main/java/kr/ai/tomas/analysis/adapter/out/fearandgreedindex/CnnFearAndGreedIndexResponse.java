package kr.ai.tomas.analysis.adapter.out.fearandgreedindex;

import static kr.ai.tomas.analysis.domain.type.FearAndGreedIndicatorType.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.analysis.domain.FearAndGreedIndex;
import kr.ai.tomas.analysis.domain.type.FearAndGreedIndicatorType;
import kr.ai.tomas.analysis.domain.type.MarketSentiment;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CnnFearAndGreedIndexResponse(
	@JsonProperty("fear_and_greed") FearAndGreed fearAndGreed,
	@JsonProperty("market_momentum_sp500") SubFearAndGreed marketMomentumSP500,
	@JsonProperty("stock_price_strength") SubFearAndGreed stockPriceStrength,
	@JsonProperty("stock_price_breadth") SubFearAndGreed stockPriceBreadth,
	@JsonProperty("put_call_options") SubFearAndGreed putCallOptions,
	@JsonProperty("market_volatility_vix") SubFearAndGreed marketVolatilityVix,
	@JsonProperty("market_volatility_vix_50") SubFearAndGreed marketVolatilityVix50,
	@JsonProperty("safe_haven_demand") SubFearAndGreed safeHavenDemand,
	@JsonProperty("junk_bond_demand") SubFearAndGreed junkBondDemand
) {
	/**
	 * CNN 응답을 공포·탐욕 지수 도메인 객체로 변환합니다.
	 *
	 * @return 공포·탐욕 지수 도메인 객체
	 */
	public FearAndGreedIndex toDomain() {
		return new FearAndGreedIndex(
			fearAndGreed.score(),
			MarketSentiment.from(fearAndGreed.rating()),
			fearAndGreed.timestamp(),
			fearAndGreed.previousClose(),
			fearAndGreed.previousOneWeek(),
			fearAndGreed.previousOneMonth(),
			fearAndGreed.previousOneYear(),
			marketMomentumSP500.toDomain(MARKET_MOMENTUM_SP500),
			stockPriceStrength.toDomain(STOCK_PRICE_STRENGTH),
			stockPriceBreadth.toDomain(STOCK_PRICE_BREADTH),
			putCallOptions.toDomain(PUT_CALL_OPTIONS),
			marketVolatilityVix.toDomain(MARKET_VOLATILITY_VIX),
			marketVolatilityVix50.toDomain(MARKET_VOLATILITY_VIX_50),
			safeHavenDemand.toDomain(SAFE_HAVEN_DEMAND),
			junkBondDemand.toDomain(JUNK_BOND_DEMAND)
		);
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record FearAndGreed(
		BigDecimal score,
		String rating,
		OffsetDateTime timestamp,
		@JsonProperty("previous_close") BigDecimal previousClose,
		@JsonProperty("previous_1_week") BigDecimal previousOneWeek,
		@JsonProperty("previous_1_month") BigDecimal previousOneMonth,
		@JsonProperty("previous_1_year") BigDecimal previousOneYear
	) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record SubFearAndGreed(
		@JsonProperty("score") BigDecimal score,
		@JsonProperty("rating") String rating
	) {
		/**
		 * CNN 세부 지표를 공포·탐욕 세부 지표 도메인 객체로 변환합니다.
		 *
		 * @param type 공포·탐욕 세부 지표 타입
		 * @return 공포·탐욕 세부 지표 도메인 객체
		 */
		public FearAndGreedIndex.Indicator toDomain(final FearAndGreedIndicatorType type) {
			return new FearAndGreedIndex.Indicator(type, type.getDescription(), score, MarketSentiment.from(rating));
		}
	}
}
