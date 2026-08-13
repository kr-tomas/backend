package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.FindMarketScheduleCommand;
import kr.ai.tomas.trading.domain.MarketSchedule;

public interface MarketCalendarPort {
	/**
	 * 외부 시장 정보 제공처에서 시장 운영 일정을 조회합니다.
	 *
	 * @param command 시장 운영 정보 조회 조건
	 * @return 조회된 시장 운영 일정
	 */
	MarketSchedule findMarketSchedule(FindMarketScheduleCommand command);
}
