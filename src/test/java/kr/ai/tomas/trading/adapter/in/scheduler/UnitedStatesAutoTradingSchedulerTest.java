package kr.ai.tomas.trading.adapter.in.scheduler;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import kr.ai.tomas.trading.adapter.in.scheduler.config.AutoTradingProperties.MarketOption;
import kr.ai.tomas.trading.adapter.in.scheduler.config.AutoTradingProperties;
import kr.ai.tomas.trading.application.command.ExecuteAutoTradingCommand;
import kr.ai.tomas.trading.application.port.in.ExecuteAutoTradingUseCase;
import kr.ai.tomas.trading.application.port.in.FindMarketScheduleUseCase;
import kr.ai.tomas.trading.application.result.MarketScheduleResult;
import kr.ai.tomas.trading.domain.type.Market;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.result.AutoTradingSettingResult;

class UnitedStatesAutoTradingSchedulerTest {
	private static final String ACCOUNT_ID = "ACCT-BROK-20260821000000-aaaaaaaaaaa";

	private final ExecuteAutoTradingUseCase executeAutoTradingUseCase = mock(ExecuteAutoTradingUseCase.class);
	private final FindMarketScheduleUseCase findMarketScheduleUseCase = mock(FindMarketScheduleUseCase.class);
	private final FindCustomerConfigurationUseCase findCustomerConfigurationUseCase =
		mock(FindCustomerConfigurationUseCase.class);

	@Test
	void 미국장에_주문할_수_있으면_미국_시장_자동매매를_실행한다() {
		/* given */
		when(findMarketScheduleUseCase.findMarketSchedule(any())).thenReturn(schedule(true));

		/* when */
		scheduler(true).executeAutoTrading();

		/* then */
		final ArgumentCaptor<ExecuteAutoTradingCommand> captor =
			ArgumentCaptor.forClass(ExecuteAutoTradingCommand.class);
		verify(executeAutoTradingUseCase).executeAutoTrading(captor.capture());
		assertThat(captor.getValue().market()).isEqualTo(Market.US);
		assertThat(captor.getValue().accountId().value()).isEqualTo(ACCOUNT_ID);
	}

	@Test
	void 미국장_자동매매가_꺼져_있으면_실행하지_않는다() {
		/* given */
		/* when */
		scheduler(false).executeAutoTrading();

		/* then */
		verifyNoInteractions(findMarketScheduleUseCase, executeAutoTradingUseCase);
	}

	@Test
	void 미국장에_주문할_수_없으면_실행하지_않는다() {
		/* given */
		when(findMarketScheduleUseCase.findMarketSchedule(any())).thenReturn(schedule(false));

		/* when */
		scheduler(true).executeAutoTrading();

		/* then */
		verifyNoInteractions(executeAutoTradingUseCase);
	}

	private UnitedStatesAutoTradingScheduler scheduler(final boolean enabled) {
		when(findCustomerConfigurationUseCase.findLatestAutoTradingSetting())
			.thenReturn(new AutoTradingSettingResult(null, "CHATGPT"));
		return new UnitedStatesAutoTradingScheduler(executeAutoTradingUseCase, findMarketScheduleUseCase,
			new AutoTradingProperties(ACCOUNT_ID, new BigDecimal("0.1"),
				new MarketOption(false, "0 */5 * * * MON-FRI", "Asia/Seoul"),
				new MarketOption(enabled, "0 */5 * * * MON-FRI", "America/New_York")),
			findCustomerConfigurationUseCase);
	}

	private MarketScheduleResult schedule(final boolean tradable) {
		return new MarketScheduleResult("NASDAQ", "US", "America/New_York", LocalDate.of(2026, 8, 21),
			true, "OPEN", tradable, null, null, null);
	}
}
