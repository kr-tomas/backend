package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.function.Supplier;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import kr.ai.tomas.trading.adapter.out.broker.config.BrokerProperties;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

class OrderExecutionGuardTest {
	private final BrokerProperties brokerProperties = mock(BrokerProperties.class);
	@SuppressWarnings("unchecked")
	private final ObjectProvider<NonProductionOrderSimulator> simulatorProvider = mock(ObjectProvider.class);
	private final OrderExecutionGuard guard = new OrderExecutionGuard(brokerProperties, simulatorProvider);

	@Test
	void 비운영_환경이면_실제_API를_호출하지_않고_시뮬레이터를_사용한다() {
		final NonProductionOrderSimulator simulator = mock(NonProductionOrderSimulator.class);
		@SuppressWarnings("unchecked") final Supplier<String> actualOrder = mock(Supplier.class);
		when(simulatorProvider.getIfAvailable()).thenReturn(simulator);
		when(simulator.execute(any())).thenReturn("simulated");

		assertThat(guard.execute(actualOrder, () -> "success")).isEqualTo("simulated");
		verifyNoInteractions(actualOrder);
	}

	@Test
	void 운영_주문이_비활성화되어_있으면_예외를_던진다() {
		when(brokerProperties.isOrderEnabled()).thenReturn(false);

		assertThatThrownBy(() -> guard.execute(() -> "actual", () -> "simulated"))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_EXECUTION_DISABLED.getCode());
	}

	@Test
	void 운영_주문이_활성화되어_있으면_실제_API를_호출한다() {
		when(brokerProperties.isOrderEnabled()).thenReturn(true);

		assertThat(guard.execute(() -> "actual", () -> "simulated")).isEqualTo("actual");
	}
}
