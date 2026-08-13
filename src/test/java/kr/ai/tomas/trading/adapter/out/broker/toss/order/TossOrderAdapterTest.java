package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.BrokerOrderCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.BrokerOrderResult;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;

class TossOrderAdapterTest {
	private final TossOrderClient client = mock(TossOrderClient.class);
	private final TossBrokerAuthTokenProvider tokenProvider = mock(TossBrokerAuthTokenProvider.class);
	private final OrderExecutionGuard executionGuard = mock(OrderExecutionGuard.class);
	private final TossOrderAdapter adapter = new TossOrderAdapter(client, tokenProvider, executionGuard);

	@Test
	void 비운영_시뮬레이션_결과를_반환한다() {
		when(executionGuard.execute(any(), any())).thenAnswer(invocation -> {
			Supplier<BrokerOrderResult> simulated = invocation.getArgument(1);
			return simulated.get();
		});

		final BrokerOrderResult result = adapter.placeOrder(command());

		assertThat(result.brokerOrderId()).startsWith("SIM-");
		verifyNoInteractions(client, tokenProvider);
	}

	@Test
	void 운영에서는_인증_후_실제_주문을_실행한다() {
		when(executionGuard.execute(any(), any())).thenAnswer(invocation -> {
			Supplier<BrokerOrderResult> actual = invocation.getArgument(0);
			return actual.get();
		});
		when(tokenProvider.provider()).thenReturn(new AuthTokenResult(
			Broker.TOSS, "token", "Bearer", LocalDateTime.now().plusHours(1)));
		when(client.placeOrder(any(), any()))
			.thenReturn(new TossOrderResponse(new TossOrderResponse.TossOrder("broker-order-1", "order-001")));

		assertThat(adapter.placeOrder(command()).brokerOrderId()).isEqualTo("broker-order-1");
	}

	@Test
	void 증권사_주문번호가_없으면_응답_오류를_던진다() {
		when(executionGuard.execute(any(), any())).thenAnswer(invocation -> {
			Supplier<BrokerOrderResult> actual = invocation.getArgument(0);
			return actual.get();
		});
		when(tokenProvider.provider()).thenReturn(new AuthTokenResult(
			Broker.TOSS, "token", "Bearer", LocalDateTime.now().plusHours(1)));
		when(client.placeOrder(any(), any())).thenReturn(new TossOrderResponse(null));

		assertThatThrownBy(() -> adapter.placeOrder(command()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.TOSS_API_RESPONSE_INVALID.getCode());
	}

	private BrokerOrderCommand command() {
		return new BrokerOrderCommand(1, new Symbol("005930"), OrderSide.BUY, OrderType.LIMIT,
			BigDecimal.ONE, BigDecimal.valueOf(70000), new ClientOrderId("order-001"));
	}
}
