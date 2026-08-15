package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.BrokerOrderCommand;
import kr.ai.tomas.trading.application.command.BrokerOrderAmendmentCommand;
import kr.ai.tomas.trading.application.command.BrokerOrderCancellationCommand;
import kr.ai.tomas.trading.application.command.FindStockOrderCommand;
import kr.ai.tomas.trading.application.result.BrokerOrderAmendmentResult;
import kr.ai.tomas.trading.application.result.BrokerOrderCancellationResult;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.BrokerOrderDetails;
import kr.ai.tomas.trading.application.result.BrokerOrderResult;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;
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

	@Test
	void 원주문_상태와_체결수량을_조회한다() {
		when(tokenProvider.provider()).thenReturn(token());
		when(client.findOrder(any(), eq("original-order"))).thenReturn(new TossOrderDetailsResponse(
			new TossOrderDetailsResponse.TossOrderDetails(BrokerOrderStatus.PARTIAL_FILLED,
				BigDecimal.TEN, new TossOrderDetailsResponse.Execution(BigDecimal.ONE))));

		final BrokerOrderDetails result = adapter.findOrder(1, "original-order");

		assertThat(result.status()).isEqualTo(BrokerOrderStatus.PARTIAL_FILLED);
		assertThat(result.filledQuantity()).isEqualByComparingTo("1");
	}

	@Test
	void 주문_목록을_공통_결과로_변환한다() {
		when(tokenProvider.provider()).thenReturn(token());
		when(client.findOrders(any(), any())).thenReturn(new TossOrdersResponse(
			new TossOrdersResponse.Result(java.util.List.of(), "next", true)));

		final var result = adapter.findOrders(new FindStockOrderCommand.Orders(Broker.TOSS, "12345678", 1,
			FindStockOrderCommand.OrderLifecycle.CLOSED, null, null, null, null, null, null, null, 20));

		assertThat(result.nextCursor()).isEqualTo("next");
		assertThat(result.hasNext()).isTrue();
	}

	@Test
	void 주문_상세를_공통_결과로_변환한다() {
		when(tokenProvider.provider()).thenReturn(token());
		when(client.findOrderForQuery(any(), eq("broker-order"))).thenReturn(new TossOrderDetailsResponse(
			new TossOrderDetailsResponse.TossOrderDetails(BrokerOrderStatus.PENDING, BigDecimal.ONE,
				new TossOrderDetailsResponse.Execution(BigDecimal.ZERO))));

		final var result = adapter.findOrder(
			new FindStockOrderCommand.Order(Broker.TOSS, "12345678", 1, "broker-order"));

		assertThat(result.status()).isEqualTo(BrokerOrderStatus.PENDING);
	}

	@Test
	void 주문_목록_응답이_없으면_예외를_던진다() {
		when(tokenProvider.provider()).thenReturn(token());
		when(client.findOrders(any(), any())).thenReturn(new TossOrdersResponse(null));

		assertThatThrownBy(() -> adapter.findOrders(new FindStockOrderCommand.Orders(Broker.TOSS, "12345678", 1,
			FindStockOrderCommand.OrderLifecycle.OPEN, null, null, null, null, null, null, null, 20)))
			.isInstanceOf(TradingException.class);
	}

	@Test
	void 주문_상세_응답이_없으면_예외를_던진다() {
		when(tokenProvider.provider()).thenReturn(token());
		when(client.findOrderForQuery(any(), any())).thenReturn(new TossOrderDetailsResponse(null));

		assertThatThrownBy(() -> adapter.findOrder(
			new FindStockOrderCommand.Order(Broker.TOSS, "12345678", 1, "broker-order")))
			.isInstanceOf(TradingException.class);
	}

	@Test
	void 원주문_조회_결과가_없으면_응답_오류를_던진다() {
		when(tokenProvider.provider()).thenReturn(token());
		when(client.findOrder(any(), eq("original-order"))).thenReturn(new TossOrderDetailsResponse(null));

		assertThatThrownBy(() -> adapter.findOrder(1, "original-order"))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.TOSS_API_RESPONSE_INVALID.getCode());
	}

	@Test
	void 운영에서는_인증_후_실제_주문_정정을_실행한다() {
		when(executionGuard.execute(any(), any())).thenAnswer(invocation -> {
			Supplier<BrokerOrderAmendmentResult> actual = invocation.getArgument(0);
			return actual.get();
		});
		when(tokenProvider.provider()).thenReturn(token());
		when(client.amendOrder(any(), eq("original-order"), any()))
			.thenReturn(new TossOrderAmendmentResponse(
				new TossOrderAmendmentResponse.TossOrder("amended-order")));

		assertThat(adapter.amendOrder(amendmentCommand()).amendedOrderId()).isEqualTo("amended-order");
	}

	@Test
	void 비운영에서는_모의_주문_정정_결과를_반환한다() {
		when(executionGuard.execute(any(), any())).thenAnswer(invocation -> {
			Supplier<BrokerOrderAmendmentResult> simulated = invocation.getArgument(1);
			return simulated.get();
		});

		assertThat(adapter.amendOrder(amendmentCommand()).amendedOrderId()).startsWith("SIM-");
		verifyNoInteractions(client, tokenProvider);
	}

	@Test
	void 정정된_주문번호가_없으면_응답_오류를_던진다() {
		when(executionGuard.execute(any(), any())).thenAnswer(invocation -> {
			Supplier<BrokerOrderAmendmentResult> actual = invocation.getArgument(0);
			return actual.get();
		});
		when(tokenProvider.provider()).thenReturn(token());
		when(client.amendOrder(any(), any(), any())).thenReturn(new TossOrderAmendmentResponse(null));

		assertThatThrownBy(() -> adapter.amendOrder(amendmentCommand()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.TOSS_API_RESPONSE_INVALID.getCode());
	}

	@Test
	void 운영에서는_인증_후_실제_주문_취소를_실행한다() {
		when(executionGuard.execute(any(), any())).thenAnswer(invocation -> {
			Supplier<BrokerOrderCancellationResult> actual = invocation.getArgument(0);
			return actual.get();
		});
		when(tokenProvider.provider()).thenReturn(token());
		when(client.cancelOrder(any(), eq("original-order"), any()))
			.thenReturn(new TossOrderCancellationResponse(
				new TossOrderCancellationResponse.TossOrder("cancelled-order")));

		assertThat(adapter.cancelOrder(cancellationCommand()).cancelledOrderId()).isEqualTo("cancelled-order");
	}

	@Test
	void 비운영에서는_모의_주문_취소_결과를_반환한다() {
		when(executionGuard.execute(any(), any())).thenAnswer(invocation -> {
			Supplier<BrokerOrderCancellationResult> simulated = invocation.getArgument(1);
			return simulated.get();
		});

		assertThat(adapter.cancelOrder(cancellationCommand()).cancelledOrderId()).startsWith("SIM-");
		verifyNoInteractions(client, tokenProvider);
	}

	@Test
	void 취소된_주문번호가_없으면_응답_오류를_던진다() {
		when(executionGuard.execute(any(), any())).thenAnswer(invocation -> {
			Supplier<BrokerOrderCancellationResult> actual = invocation.getArgument(0);
			return actual.get();
		});
		when(tokenProvider.provider()).thenReturn(token());
		when(client.cancelOrder(any(), any(), any())).thenReturn(new TossOrderCancellationResponse(null));

		assertThatThrownBy(() -> adapter.cancelOrder(cancellationCommand()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.TOSS_API_RESPONSE_INVALID.getCode());
	}

	private BrokerOrderCommand command() {
		return new BrokerOrderCommand(1, new Symbol("005930"), OrderSide.BUY, OrderType.LIMIT,
			BigDecimal.ONE, BigDecimal.valueOf(70000), new ClientOrderId("order-001"));
	}

	private BrokerOrderAmendmentCommand amendmentCommand() {
		return new BrokerOrderAmendmentCommand(1, "original-order", OrderType.LIMIT,
			BigDecimal.ONE, BigDecimal.valueOf(70000));
	}

	private BrokerOrderCancellationCommand cancellationCommand() {
		return new BrokerOrderCancellationCommand(1, "original-order", BigDecimal.ONE);
	}

	private AuthTokenResult token() {
		return new AuthTokenResult(Broker.TOSS, "token", "Bearer", LocalDateTime.now().plusHours(1));
	}
}
