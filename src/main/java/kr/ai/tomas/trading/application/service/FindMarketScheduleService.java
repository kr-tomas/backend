package kr.ai.tomas.trading.application.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.application.command.FindMarketScheduleCommand;
import kr.ai.tomas.trading.application.port.in.FindMarketScheduleUseCase;
import kr.ai.tomas.trading.application.port.out.MarketCalendarCachePort;
import kr.ai.tomas.trading.application.port.out.MarketCalendarPort;
import kr.ai.tomas.trading.application.result.MarketScheduleResult;
import kr.ai.tomas.trading.domain.MarketSchedule;
import kr.ai.tomas.trading.domain.type.Market;
import lombok.RequiredArgsConstructor;

/**
 * 시장 운영 정보를 캐시 우선으로 조회합니다.
 *
 * <p>캐시 키에 기준 일자가 들어가므로 날이 바뀌면 자연히 새로 조회합니다. 캐시가 비어 있는 상태에서 외부 조회가 실패하면
 * 직전 일자의 일정으로 잘못된 거래 가능 판단을 내리지 않도록 예외를 그대로 전파합니다.
 *
 * <p>모든 세션 시각은 시간대에 의존하지 않는 절대 시각으로 다루므로, 해외 시장의 서머타임 전환은 증권사가 내려주는
 * 시각 그대로 반영됩니다.
 */
@UseCase
@RequiredArgsConstructor
public class FindMarketScheduleService implements FindMarketScheduleUseCase {
	private final MarketCalendarPort marketCalendarPort;
	private final MarketCalendarCachePort marketCalendarCachePort;
	private final Clock clock;

	/**
	 * 지정한 시장의 운영 정보를 조회합니다.
	 *
	 * @param command 시장 운영 정보 조회 조건
	 * @return 조회된 시장 운영 정보
	 */
	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public MarketScheduleResult findMarketSchedule(
		final FindMarketScheduleCommand command
	) {
		return toResult(command);
	}

	/**
	 * 지원하는 모든 시장의 운영 정보를 조회합니다.
	 *
	 * @param baseDate 기준 일자, {@code null}이면 현재 일자를 사용합니다
	 * @return 시장별 운영 정보 목록
	 */
	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public List<MarketScheduleResult> findMarketSchedules(
		final LocalDate baseDate
	) {
		return Arrays.stream(Market.values())
			.map(market -> toResult(new FindMarketScheduleCommand(market, baseDate)))
			.toList();
	}

	/**
	 * 시장 운영 일정을 조회해 현재 시각 기준 결과로 변환합니다.
	 *
	 * @param command 시장 운영 정보 조회 조건
	 * @return 변환된 시장 운영 정보
	 */
	private MarketScheduleResult toResult(
		final FindMarketScheduleCommand command
	) {
		final FindMarketScheduleCommand resolvedCommand = resolveBaseDate(command);
		final MarketSchedule schedule = marketCalendarCachePort.findMarketSchedule(resolvedCommand)
			.orElseGet(() -> marketCalendarCachePort.saveMarketSchedule(
				resolvedCommand,
				marketCalendarPort.findMarketSchedule(resolvedCommand)
			));

		return MarketScheduleResult.from(schedule, Instant.now(clock));
	}

	/**
	 * 기준 일자가 없으면 시장 현지 시간대의 현재 일자로 채웁니다.
	 *
	 * <p>증권사 시장 캘린더의 기준 일자가 시장 현지 날짜이므로 같은 기준으로 맞춥니다.
	 *
	 * @param command 시장 운영 정보 조회 조건
	 * @return 기준 일자가 채워진 조회 조건
	 */
	private FindMarketScheduleCommand resolveBaseDate(
		final FindMarketScheduleCommand command
	) {
		if (command.baseDate() != null) {
			return command;
		}

		final ZoneId marketZone = command.market().zoneId();
		return new FindMarketScheduleCommand(command.market(), LocalDate.now(clock.withZone(marketZone)));
	}
}
