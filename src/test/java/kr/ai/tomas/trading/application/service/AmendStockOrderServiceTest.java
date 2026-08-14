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
import kr.ai.tomas.trading.application.command.AmendStockOrderCommand;
import kr.ai.tomas.trading.application.port.out.BrokerOrderAmendmentPort;
import kr.ai.tomas.trading.application.port.out.OrderAmendmentHistoryPort;
import kr.ai.tomas.trading.application.result.BrokerOrderAmendmentResult;
import kr.ai.tomas.trading.application.result.BrokerOrderDetails;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import kr.ai.tomas.trading.domain.type.OrderType;

class AmendStockOrderServiceTest {
	private static final Instant NOW = Instant.parse("2026-08-14T00:00:00Z");
	private final BrokerOrderAmendmentPort amendmentPort = mock(BrokerOrderAmendmentPort.class);
	private final OrderAmendmentHistoryPort historyPort = mock(OrderAmendmentHistoryPort.class);
	private final EventTraceContext traceContext = new EventTraceContext();
	private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
	private final AmendStockOrderService service = new AmendStockOrderService(
		amendmentPort, historyPort, traceContext, clock, new ClientOrderIdGenerator(clock, "1"));

	@Test
	void 주문을_정정하고_성공_이력을_저장한다() {
		traceContext.push(trace());
		when(amendmentPort.findOrder(1, "original-order"))
			.thenReturn(new BrokerOrderDetails(BrokerOrderStatus.PARTIAL_FILLED, BigDecimal.TEN, BigDecimal.ONE));
		when(amendmentPort.amendOrder(any())).thenReturn(new BrokerOrderAmendmentResult("amended-order"));

		final var result = service.amendOrder(command());
		traceContext.pop();

		assertThat(result.requestId()).hasSize(36).startsWith("TOSS20260814000000");
		assertThat(result.originalOrderId()).isEqualTo("original-order");
		assertThat(result.amendedOrderId()).isEqualTo("amended-order");
		assertThat(result.status()).isEqualTo(OrderRequestStatus.SUCCESS);
		verify(historyPort).prepare(any());
		verify(historyPort).complete(argThat(history -> history.status() == OrderRequestStatus.SUCCESS));
	}

	@Test
	void 주문_정정이_실패하면_실패_이력을_저장한다() {
		traceContext.push(trace());
		when(amendmentPort.findOrder(1, "original-order"))
			.thenReturn(new BrokerOrderDetails(BrokerOrderStatus.FILLED, BigDecimal.TEN, BigDecimal.TEN));

		assertThatThrownBy(() -> service.amendOrder(command()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_AMENDMENT_NOT_ALLOWED.getCode());
		traceContext.pop();

		verify(historyPort).complete(argThat(history -> history.status() == OrderRequestStatus.FAILED
			&& history.errorCode().equals(TradingErrorCode.ORDER_AMENDMENT_NOT_ALLOWED.getCode())));
		verify(amendmentPort, never()).amendOrder(any());
	}

	private AmendStockOrderCommand command() {
		return new AmendStockOrderCommand(Broker.TOSS, 1, "original-order", OrderType.LIMIT,
			BigDecimal.valueOf(9), BigDecimal.valueOf(70000));
	}

	private EventTrace trace() {
		return EventTrace.original(new EventId("2026081400000000TRAD" + "a".repeat(32) + "00"));
	}
}
