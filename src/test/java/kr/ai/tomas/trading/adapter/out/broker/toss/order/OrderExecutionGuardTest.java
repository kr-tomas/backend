package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.adapter.out.broker.config.BrokerProperties;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

class OrderExecutionGuardTest {
	private final BrokerProperties brokerProperties = mock(BrokerProperties.class);
	private final OrderExecutionGuard guard = new OrderExecutionGuard(brokerProperties);

	@Test
	void 주문_실행이_비활성화되어_있으면_예외를_던진다() {
		/* given */
		when(brokerProperties.isOrderEnabled()).thenReturn(false);

		/* when, then */
		assertThatThrownBy(guard::ensureEnabled)
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_EXECUTION_DISABLED.getCode());
	}

	@Test
	void 주문_실행이_활성화되어_있으면_통과한다() {
		/* given */
		when(brokerProperties.isOrderEnabled()).thenReturn(true);

		/* when, then */
		assertThatCode(guard::ensureEnabled).doesNotThrowAnyException();
	}
}
