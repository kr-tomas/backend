package kr.ai.tomas.trading.application.port.in;

import java.time.LocalDate;
import java.util.List;

import kr.ai.tomas.trading.application.command.FindMarketScheduleCommand;
import kr.ai.tomas.trading.application.result.MarketScheduleResult;

public interface FindMarketScheduleUseCase {
	/**
	 * 지정한 시장의 운영 정보를 조회합니다.
	 *
	 * @param command 시장 운영 정보 조회 조건
	 * @return 조회된 시장 운영 정보
	 */
	MarketScheduleResult findMarketSchedule(FindMarketScheduleCommand command);

	/**
	 * 지원하는 모든 시장의 운영 정보를 조회합니다.
	 *
	 * @param baseDate 기준 일자, {@code null}이면 현재 일자를 사용합니다
	 * @return 시장별 운영 정보 목록
	 */
	List<MarketScheduleResult> findMarketSchedules(LocalDate baseDate);
}
