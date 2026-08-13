package kr.ai.tomas.trading.adapter.out.broker.toss.market;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindMarketScheduleCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.MarketSchedule;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Market;

@ExtendWith(MockitoExtension.class)
class TossMarketCalendarAdapterTest {
	@InjectMocks
	private TossMarketCalendarAdapter adapter;
	@Mock
	private TossMarketCalendarClient client;
	@Mock
	private TossBrokerAuthTokenProvider tokenProvider;

	@ParameterizedTest
	@EnumSource(Market.class)
	void 시장별_캘린더를_조회한다(final Market market) {
		/* given */
		final LocalDate baseDate = LocalDate.of(2026, 5, 7);
		final FindMarketScheduleCommand command = new FindMarketScheduleCommand(market, baseDate);
		final MarketSchedule expected = mock(MarketSchedule.class);
		when(tokenProvider.provider()).thenReturn(new AuthTokenResult(
			Broker.TOSS, "access-token", "Bearer", LocalDateTime.now().plusHours(1)));

		if (market == Market.KR) {
			final TossKrMarketCalendarResponse response = mock(TossKrMarketCalendarResponse.class);
			when(client.findKrMarketCalendar("access-token", baseDate)).thenReturn(response);
			when(response.toSchedule()).thenReturn(expected);
		} else {
			final TossUsMarketCalendarResponse response = mock(TossUsMarketCalendarResponse.class);
			when(client.findUsMarketCalendar("access-token", baseDate)).thenReturn(response);
			when(response.toSchedule()).thenReturn(expected);
		}

		/* when */
		final MarketSchedule actual = adapter.findMarketSchedule(command);

		/* then */
		assertThat(actual).isSameAs(expected);
	}
}
