package kr.ai.tomas.trading.adapter.in.scheduler;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.application.port.in.ExecuteAutoTradingUseCase;
import kr.ai.tomas.trading.application.port.in.FindMarketScheduleUseCase;
import kr.ai.tomas.trading.application.result.MarketScheduleResult;

class AutoTradingSchedulerTest {
	private final ExecuteAutoTradingUseCase executeAutoTradingUseCase = mock(ExecuteAutoTradingUseCase.class);
	private final FindMarketScheduleUseCase findMarketScheduleUseCase = mock(FindMarketScheduleUseCase.class);

	@Test
	void 주문할_수_있는_시장이_있으면_자동매매를_실행한다() {
		/* given */
		when(findMarketScheduleUseCase.findMarketSchedules(null))
			.thenReturn(List.of(market(false), market(true)));

		/* when */
		scheduler(true).executeAutoTrading();

		/* then */
		verify(executeAutoTradingUseCase).executeAutoTrading(any());
	}

	@Test
	void 자동매매가_꺼져_있으면_실행하지_않는다() {
		/* given */
		/* when */
		scheduler(false).executeAutoTrading();

		/* then */
		verifyNoInteractions(findMarketScheduleUseCase, executeAutoTradingUseCase);
	}

	@Test
	void 주문할_수_있는_시장이_없으면_실행하지_않는다() {
		/* given */
		when(findMarketScheduleUseCase.findMarketSchedules(null)).thenReturn(List.of(market(false)));

		/* when */
		scheduler(true).executeAutoTrading();

		/* then */
		verifyNoInteractions(executeAutoTradingUseCase);
	}

	private AutoTradingScheduler scheduler(final boolean enabled) {
		return new AutoTradingScheduler(executeAutoTradingUseCase, findMarketScheduleUseCase,
			new AutoTradingProperties(enabled, "TOSS", 1, new BigDecimal("0.1")));
	}

	private MarketScheduleResult market(final boolean tradable) {
		return new MarketScheduleResult("KRX", "KR", "Asia/Seoul", LocalDate.of(2026, 8, 21),
			true, "OPEN", tradable, null, null, null);
	}
}
