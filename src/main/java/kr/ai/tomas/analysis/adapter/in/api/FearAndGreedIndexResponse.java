package kr.ai.tomas.analysis.adapter.in.api;

import java.math.BigDecimal;
import java.util.List;

import kr.ai.tomas.analysis.application.result.FearAndGreedIndexResult;

public record FearAndGreedIndexResponse(
	BigDecimal score,
	String sentiment,
	BigDecimal previousClose,
	BigDecimal previousOneWeek,
	BigDecimal previousOneMonth,
	BigDecimal previousOneYear,
	List<IndicatorResponse> indicators
) {
	/**
	 * 애플리케이션 조회 결과를 API 응답으로 변환합니다.
	 *
	 * @param result 공포·탐욕 지수 조회 결과
	 * @return 공포·탐욕 지수 API 응답
	 */
	public static FearAndGreedIndexResponse from(final FearAndGreedIndexResult result) {
		return new FearAndGreedIndexResponse(
			result.score(),
			result.sentiment().name(),
			result.previousClose(),
			result.previousOneWeek(),
			result.previousOneMonth(),
			result.previousOneYear(),
			result.indicators().stream()
				.map(IndicatorResponse::from)
				.toList()
		);
	}

	public record IndicatorResponse(
		String enName,
		String krName,
		String description,
		BigDecimal score,
		String sentiment
	) {
		/**
		 * 애플리케이션 세부 지표 결과를 API 응답으로 변환합니다.
		 *
		 * @param result 세부 지표 조회 결과
		 * @return 세부 지표 API 응답
		 */
		private static IndicatorResponse from(final FearAndGreedIndexResult.IndicatorResult result) {
			return new IndicatorResponse(
				result.type().getEnName()
				, result.type().getKrName()
				, result.type().getDescription()
				, result.score()
				, result.sentiment().name());
		}
	}
}
