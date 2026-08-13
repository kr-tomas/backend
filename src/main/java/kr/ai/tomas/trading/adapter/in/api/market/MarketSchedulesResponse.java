package kr.ai.tomas.trading.adapter.in.api.market;

import java.util.List;

import kr.ai.tomas.trading.application.result.MarketScheduleResult;

/**
 * 시장 운영 정보 목록 API 응답입니다.
 *
 * @param markets 시장별 운영 정보 목록
 */
public record MarketSchedulesResponse(
	List<MarketScheduleResponse> markets
) {
	/**
	 * 시장 운영 정보 조회 결과 목록을 API 응답으로 변환합니다.
	 *
	 * @param results 시장 운영 정보 조회 결과 목록
	 * @return 변환된 시장 운영 정보 목록 API 응답
	 */
	public static MarketSchedulesResponse from(
		final List<MarketScheduleResult> results
	) {
		final List<MarketScheduleResponse> markets = results.stream()
			.map(MarketScheduleResponse::from)
			.toList();

		return new MarketSchedulesResponse(markets);
	}
}
