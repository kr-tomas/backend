package kr.ai.tomas.analysis.adapter.out.fearandgreedindex;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import kr.ai.tomas.analysis.domain.type.FearAndGreedIndicatorType;
import kr.ai.tomas.analysis.domain.FearAndGreedIndex;
import kr.ai.tomas.analysis.domain.type.MarketSentiment;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
class CnnFearAndGreedIndexResponseTest {
	/**
	 * CNN JSON 응답을 역직렬화하여 공포·탐욕 지수 도메인 객체로 변환하는지 검증합니다.
	 *
	 * @throws Exception JSON 역직렬화에 실패한 경우
	 */
	@Test
	@DisplayName("CNN 응답을 공포·탐욕 지수로 변환한다")
	void CNN_응답을_공포_탐욕_지수로_변환한다() throws Exception {
		/* given */
		String json = """
			{
			  "fear_and_greed": {
			    "score": 63.6857142857143,
			    "rating": "greed",
			    "timestamp": "2026-08-07T23:59:47+00:00",
			    "previous_close": 59.7142857142857,
			    "previous_1_week": 45.2285714285714,
			    "previous_1_month": 39.771428571428565,
			    "previous_1_year": 54.71428571428572
			  },
			  "market_momentum_sp500": {"score": 79.8, "rating": "extreme greed"},
			  "stock_price_strength": {"score": 68.1, "rating": "greed"},
			  "stock_price_breadth": {"score": 52.2, "rating": "neutral"},
			  "put_call_options": {"score": 41.3, "rating": "fear"},
			  "market_volatility_vix": {"score": 35.4, "rating": "fear"},
			  "market_volatility_vix_50": {"score": 22.5, "rating": "extreme fear"},
			  "safe_haven_demand": {"score": 64.6, "rating": "greed"},
			  "junk_bond_demand": {"score": 55.7, "rating": "greed"},
			  "fear_and_greed_historical": {"data": []}
			}
			""";
		log.info("CNN 공포·탐욕 지수 JSON 변환을 테스트합니다.");

		/* when */
		CnnFearAndGreedIndexResponse response = new ObjectMapper()
			.readValue(json, CnnFearAndGreedIndexResponse.class);
		FearAndGreedIndex actual = response.toDomain();

		/* then */
		assertThat(actual.score()).isEqualByComparingTo(new BigDecimal("63.6857142857143"));
		assertThat(actual.sentiment()).isEqualTo(MarketSentiment.GREED);
		assertThat(actual.measuredAt()).isEqualTo(OffsetDateTime.parse("2026-08-07T23:59:47Z"));
		assertThat(actual.previousClose()).isEqualByComparingTo("59.7142857142857");
		assertThat(actual.previousOneWeek()).isEqualByComparingTo("45.2285714285714");
		assertThat(actual.previousOneMonth()).isEqualByComparingTo("39.771428571428565");
		assertThat(actual.previousOneYear()).isEqualByComparingTo("54.71428571428572");
		assertThat(actual.marketMomentumSP500().type())
			.isEqualTo(FearAndGreedIndicatorType.MARKET_MOMENTUM_SP500);
		assertThat(actual.marketMomentumSP500().score()).isEqualByComparingTo("79.8");
		assertThat(actual.marketMomentumSP500().sentiment()).isEqualTo(MarketSentiment.EXTREME_GREED);
		assertThat(actual.stockPriceStrength().score()).isEqualByComparingTo("68.1");
		assertThat(actual.stockPriceStrength().sentiment()).isEqualTo(MarketSentiment.GREED);
		assertThat(actual.stockPriceBreadth().score()).isEqualByComparingTo("52.2");
		assertThat(actual.stockPriceBreadth().sentiment()).isEqualTo(MarketSentiment.NEUTRAL);
		assertThat(actual.putCallOptions().score()).isEqualByComparingTo("41.3");
		assertThat(actual.putCallOptions().sentiment()).isEqualTo(MarketSentiment.FEAR);
		assertThat(actual.marketVolatilityVix().score()).isEqualByComparingTo("35.4");
		assertThat(actual.marketVolatilityVix().sentiment()).isEqualTo(MarketSentiment.FEAR);
		assertThat(actual.marketVolatilityVix50().score()).isEqualByComparingTo("22.5");
		assertThat(actual.marketVolatilityVix50().sentiment()).isEqualTo(MarketSentiment.EXTREME_FEAR);
		assertThat(actual.safeHavenDemand().score()).isEqualByComparingTo("64.6");
		assertThat(actual.safeHavenDemand().sentiment()).isEqualTo(MarketSentiment.GREED);
		assertThat(actual.junkBondDemand().score()).isEqualByComparingTo("55.7");
		assertThat(actual.junkBondDemand().sentiment()).isEqualTo(MarketSentiment.GREED);
		assertThat(actual.junkBondDemand().type()).isEqualTo(FearAndGreedIndicatorType.JUNK_BOND_DEMAND);
		log.info("CNN 응답 변환 결과입니다. score={}, sentiment={}, measuredAt={}",
			actual.score(), actual.sentiment(), actual.measuredAt());
	}
}
