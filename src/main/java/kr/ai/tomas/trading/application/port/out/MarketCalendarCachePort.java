package kr.ai.tomas.trading.application.port.out;

import java.util.Optional;

import kr.ai.tomas.trading.application.command.FindMarketScheduleCommand;
import kr.ai.tomas.trading.domain.MarketSchedule;

public interface MarketCalendarCachePort {
	/**
	 * 캐시된 시장 운영 일정을 조회합니다.
	 *
	 * @param command 시장 운영 정보 조회 조건
	 * @return 캐시된 시장 운영 일정, 없으면 빈 값
	 */
	Optional<MarketSchedule> findMarketSchedule(FindMarketScheduleCommand command);

	/**
	 * 시장 운영 일정을 캐시에 저장합니다.
	 *
	 * @param command 시장 운영 정보 조회 조건
	 * @param schedule 저장할 시장 운영 일정
	 * @return 저장한 시장 운영 일정
	 */
	MarketSchedule saveMarketSchedule(FindMarketScheduleCommand command, MarketSchedule schedule);
}
