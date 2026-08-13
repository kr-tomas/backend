package kr.ai.tomas.trading.application.result;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import kr.ai.tomas.trading.domain.MarketSchedule;
import kr.ai.tomas.trading.domain.MarketSession;

/**
 * 시장 운영 정보 조회 결과입니다.
 *
 * <p>토스증권 시장 캘린더는 휴장 사유를 제공하지 않아 결과에 포함하지 않습니다.
 *
 * @param marketCode 시장 코드
 * @param country 시장이 속한 국가 코드
 * @param zoneId 시장의 현지 시간대
 * @param baseDate 기준 일자
 * @param businessDay 기준 일자의 영업일 여부
 * @param status 판단 시각의 시장 운영 상태
 * @param tradable 판단 시각의 주문 접수 가능 여부
 * @param regularOpenAt 정규장 개장 시각, 없으면 {@code null}
 * @param regularCloseAt 정규장 폐장 시각, 없으면 {@code null}
 * @param nextOpenAt 다음 개장 시각, 없으면 {@code null}
 */
public record MarketScheduleResult(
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
	 * 시장 운영 일정을 판단 시각 기준의 조회 결과로 변환합니다.
	 *
	 * @param schedule 변환할 시장 운영 일정
	 * @param at 운영 상태를 판단할 시각
	 * @return 변환된 시장 운영 정보 조회 결과
	 */
	public static MarketScheduleResult from(
		final MarketSchedule schedule,
		final Instant at
	) {
		final Optional<MarketSession> regularMarket = schedule.regularMarket();

		return new MarketScheduleResult(
			schedule.market().code(),
			schedule.market().country(),
			schedule.market().zoneId().getId(),
			schedule.today().date(),
			schedule.today().businessDay(),
			schedule.statusAt(at).name(),
			schedule.tradableAt(at),
			regularMarket.map(MarketSession::startTime).orElse(null),
			regularMarket.map(MarketSession::endTime).orElse(null),
			schedule.nextOpenAt(at).orElse(null)
		);
	}
}
