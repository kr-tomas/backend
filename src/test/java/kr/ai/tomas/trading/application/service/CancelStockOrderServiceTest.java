package kr.ai.tomas.trading.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.trading.application.command.CancelStockOrderCommand;
import kr.ai.tomas.trading.application.port.out.BrokerOrderCancellationPort;
import kr.ai.tomas.trading.application.port.out.OrderCancellationHistoryPort;
import kr.ai.tomas.trading.application.result.BrokerOrderCancellationResult;
import kr.ai.tomas.trading.application.result.BrokerOrderDetails;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;

class CancelStockOrderServiceTest {
	private static final Instant NOW = Instant.parse("2026-08-15T00:00:00Z");
	private final BrokerOrderCancellationPort cancellationPort = mock(BrokerOrderCancellationPort.class);
	private final OrderCancellationHistoryPort historyPort = mock(OrderCancellationHistoryPort.class);
	private final EventTraceContext traceContext = new EventTraceContext();
	private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
	private final CancelStockOrderService service = new CancelStockOrderService(
		cancellationPort, historyPort, traceContext, clock);

	@Test
	void 주문을_취소하고_성공_이력을_저장한다() {
		traceContext.push(trace());
		when(cancellationPort.findOrder(1, "original-order"))
			.thenReturn(new BrokerOrderDetails(BrokerOrderStatus.PARTIAL_FILLED, BigDecimal.TEN, BigDecimal.ONE));
		when(cancellationPort.cancelOrder(any())).thenReturn(new BrokerOrderCancellationResult("cancelled-order"));

		final var result = service.cancelOrder(command());
		traceContext.pop();

		assertThat(result.originalOrderId()).isEqualTo("original-order");
		assertThat(result.orderId()).isEqualTo("cancelled-order");
		assertThat(result.status()).isEqualTo(OrderRequestStatus.SUCCESS);
		verify(historyPort).prepare(any());
		verify(historyPort).complete(argThat(history -> history.status() == OrderRequestStatus.SUCCESS));
	}

	@Test
	void 주문_취소가_실패하면_실패_이력을_저장한다() {
		traceContext.push(trace());
		when(cancellationPort.findOrder(1, "original-order"))
			.thenReturn(new BrokerOrderDetails(BrokerOrderStatus.FILLED, BigDecimal.TEN, BigDecimal.TEN));

		assertThatThrownBy(() -> service.cancelOrder(command()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_CANCELLATION_NOT_ALLOWED.getCode());
		traceContext.pop();

		verify(historyPort).complete(argThat(history -> history.status() == OrderRequestStatus.FAILED
			&& history.errorCode().equals(TradingErrorCode.ORDER_CANCELLATION_NOT_ALLOWED.getCode())));
		verify(cancellationPort, never()).cancelOrder(any());
	}

	private CancelStockOrderCommand command() {
		return new CancelStockOrderCommand(Broker.TOSS, 1, "original-order", BigDecimal.valueOf(9));
	}

	private EventTrace trace() {
		return EventTrace.original(new EventId("2026081500000000TRAD" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00"));
	}
}
