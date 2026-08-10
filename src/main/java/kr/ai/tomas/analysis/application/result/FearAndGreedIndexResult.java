package kr.ai.tomas.analysis.application.result;

import java.math.BigDecimal;
import java.util.List;

import kr.ai.tomas.analysis.domain.FearAndGreedIndex;
import kr.ai.tomas.analysis.domain.type.FearAndGreedIndicatorType;
import kr.ai.tomas.analysis.domain.type.MarketSentiment;
import lombok.Builder;

public record FearAndGreedIndexResult(
	BigDecimal score,
	MarketSentiment sentiment,
	BigDecimal previousClose,
	BigDecimal previousOneWeek,
	BigDecimal previousOneMonth,
	BigDecimal previousOneYear,
	List<IndicatorResult> indicators
) {
	/**
	 * 공포·탐욕 지수 도메인 객체를 애플리케이션 결과로 변환합니다.
	 *
	 * @param index 공포·탐욕 지수 도메인 객체
	 * @return 공포·탐욕 지수 조회 결과
	 */
	public static FearAndGreedIndexResult from(final FearAndGreedIndex index) {
		return new FearAndGreedIndexResult(
			index.score(),
			index.sentiment(),
			index.previousClose(),
			index.previousOneWeek(),
			index.previousOneMonth(),
			index.previousOneYear(),
			List.of(
				IndicatorResult.from(index.marketMomentumSP500()),
				IndicatorResult.from(index.stockPriceStrength()),
				IndicatorResult.from(index.stockPriceBreadth()),
				IndicatorResult.from(index.putCallOptions()),
				IndicatorResult.from(index.marketVolatilityVix()),
				IndicatorResult.from(index.marketVolatilityVix50()),
				IndicatorResult.from(index.safeHavenDemand()),
				IndicatorResult.from(index.junkBondDemand())
			)
		);
	}

	@Builder
	public record IndicatorResult(
		FearAndGreedIndicatorType type,
		BigDecimal score,
		MarketSentiment sentiment
	) {
		/**
		 * 세부 지표 도메인 객체를 애플리케이션 결과로 변환합니다.
		 *
		 * @param indicator 세부 지표 도메인 객체
		 * @return 세부 지표 조회 결과
		 */
		private static IndicatorResult from(final FearAndGreedIndex.Indicator indicator) {
			return IndicatorResult.builder()
				.type(indicator.type())
				.score(indicator.score())
				.sentiment(indicator.sentiment())
				.build();
		}
	}
}
