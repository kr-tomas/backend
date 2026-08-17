package kr.ai.tomas.trading.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.trading.application.command.PlaceStockOrderCommand;
import kr.ai.tomas.trading.application.command.RecordOrderHistoryCommand;
import kr.ai.tomas.trading.application.port.out.BrokerOrderPort;
import kr.ai.tomas.trading.application.port.out.OrderHistoryPort;
import kr.ai.tomas.trading.application.result.BrokerOrderResult;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;
import kr.ai.tomas.trading.domain.type.StockMarket;

class PlaceStockOrderServiceTest {
	private static final Instant NOW = Instant.parse("2026-08-13T00:00:00Z");
	private final BrokerOrderPort brokerOrderPort = mock(BrokerOrderPort.class);
	private final OrderHistoryPort historyPort = mock(OrderHistoryPort.class);
	private final EventTraceContext traceContext = new EventTraceContext();
	private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
	private final PlaceStockOrderService service = new PlaceStockOrderService(
		brokerOrderPort, historyPort, traceContext, clock, new ClientOrderIdGenerator(clock, "1"));

	@Test
	void 주문을_실행하고_성공_이력을_저장한다() {
		traceContext.push(trace());
		when(brokerOrderPort.placeOrder(any())).thenReturn(new BrokerOrderResult("broker-order-1"));

		final var result = service.placeOrder(command());
		traceContext.pop();

		assertThat(result.requestId())
			.hasSize(36)
			.startsWith("TOSS20260813000000");
		assertThat(result.brokerOrderId()).isEqualTo("broker-order-1");
		assertThat(result.orderStatus()).isEqualTo(OrderRequestStatus.SUCCESS);
		assertThat(result.acceptedAt()).isEqualTo(NOW);
		verify(historyPort).prepare(any());
		verify(historyPort).complete(argThat(command -> command.status() == OrderRequestStatus.SUCCESS
			&& command.brokerOrderId().equals("broker-order-1")));
	}

	@Test
	void 주문이_실패하면_실패_이력을_저장하고_예외를_전파한다() {
		traceContext.push(trace());
		when(brokerOrderPort.placeOrder(any()))
			.thenThrow(new TradingException(TradingErrorCode.ORDER_SIMULATION_FAILED));

		assertThatThrownBy(() -> service.placeOrder(command()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_SIMULATION_FAILED.getCode());
		traceContext.pop();

		final ArgumentCaptor<RecordOrderHistoryCommand.Complete> captor =
			ArgumentCaptor.forClass(RecordOrderHistoryCommand.Complete.class);
		verify(historyPort).complete(captor.capture());
		assertThat(captor.getValue().status()).isEqualTo(OrderRequestStatus.FAILED);
		assertThat(captor.getValue().errorCode()).isEqualTo(TradingErrorCode.ORDER_SIMULATION_FAILED.getCode());
	}

	private PlaceStockOrderCommand command() {
		return new PlaceStockOrderCommand(Broker.TOSS, "1234567890", 1, StockMarket.KOSPI,
			new Symbol("005930"), OrderSide.BUY, OrderType.LIMIT, BigDecimal.ONE,
			BigDecimal.valueOf(70000), Currency.KRW);
	}

	private EventTrace trace() {
		return EventTrace.original(new EventId("2026081300000000TRAD" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00"));
	}
}
