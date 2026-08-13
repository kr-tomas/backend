package kr.ai.tomas.trading.adapter.in.api.market;

import java.time.Instant;
import java.time.LocalDate;

import kr.ai.tomas.trading.application.result.MarketScheduleResult;

/**
 * 시장 운영 정보 API 응답입니다.
 *
 * @param marketCode 시장 코드
 * @param country 시장이 속한 국가 코드
 * @param zoneId 시장의 현지 시간대
 * @param baseDate 기준 일자
 * @param businessDay 기준 일자의 영업일 여부
 * @param status 조회 시각의 시장 운영 상태
 * @param tradable 조회 시각의 주문 접수 가능 여부
 * @param regularOpenAt 정규장 개장 시각
 * @param regularCloseAt 정규장 폐장 시각
 * @param nextOpenAt 다음 개장 시각
 */
public record MarketScheduleResponse(
	String marketCode,
	String country,
	String zoneId,
	LocalDate baseDate,
	boolean businessDay,
	String status,
	boolean tradable,
	Instant regularOpenAt,
	Instant regularCloseAt,
	Instant nextOpenAt
) {
	/**
	 * 시장 운영 정보 조회 결과를 API 응답으로 변환합니다.
	 *
	 * @param result 시장 운영 정보 조회 결과
	 * @return 변환된 시장 운영 정보 API 응답
	 */
	public static MarketScheduleResponse from(
		final MarketScheduleResult result
	) {
		return new MarketScheduleResponse(
			result.marketCode(),
			result.country(),
			result.zoneId(),
			result.baseDate(),
			result.businessDay(),
			result.status(),
			result.tradable(),
			result.regularOpenAt(),
			result.regularCloseAt(),
			result.nextOpenAt()
		);
	}
}
