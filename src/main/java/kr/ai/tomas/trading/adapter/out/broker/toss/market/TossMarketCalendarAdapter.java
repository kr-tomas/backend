package kr.ai.tomas.trading.adapter.out.broker.toss.market;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindMarketScheduleCommand;
import kr.ai.tomas.trading.application.port.out.MarketCalendarPort;
import kr.ai.tomas.trading.domain.MarketSchedule;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Adapter(type = AdapterType.OUT)
public class TossMarketCalendarAdapter implements MarketCalendarPort {
	private final TossMarketCalendarClient tossMarketCalendarClient;
	private final TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	/**
	 * 토스증권 API를 통해 시장 운영 일정을 조회합니다.
	 *
	 * @param command 시장 운영 정보 조회 조건
	 * @return 조회된 시장 운영 일정
	 */
	@Override
	public MarketSchedule findMarketSchedule(
		final FindMarketScheduleCommand command
	) {
		final String accessToken = tossBrokerAuthTokenProvider.provider().accessToken();

		return switch (command.market()) {
			case KR -> tossMarketCalendarClient
				.findKrMarketCalendar(accessToken, command.baseDate())
				.toSchedule();
			case US -> tossMarketCalendarClient
				.findUsMarketCalendar(accessToken, command.baseDate())
				.toSchedule();
		};
	}
}
