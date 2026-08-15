package kr.ai.tomas.trading.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.command.FindStockOrderCommand;
import kr.ai.tomas.trading.application.port.out.BrokerOrderQueryPort;
import kr.ai.tomas.trading.application.port.out.BrokerStockPort;
import kr.ai.tomas.trading.application.port.out.OrderHistoryQueryPort;
import kr.ai.tomas.trading.application.result.BrokerOrderQueryResult;
import kr.ai.tomas.trading.application.result.OrderHistoryQueryResult;
import kr.ai.tomas.trading.application.result.StockResult;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;
import kr.ai.tomas.trading.domain.type.SecurityType;
import kr.ai.tomas.trading.domain.type.StockMarket;
import kr.ai.tomas.trading.domain.type.StockStatus;

class FindStockOrderServiceTest {
	private final BrokerOrderQueryPort brokerPort = mock(BrokerOrderQueryPort.class);
	private final OrderHistoryQueryPort historyPort = mock(OrderHistoryQueryPort.class);
	private final BrokerStockPort stockPort = mock(BrokerStockPort.class);
	private final FindStockOrderService service = new FindStockOrderService(brokerPort, historyPort, stockPort);

	@Test
	void 주문_목록에_내부_식별자와_종목명을_결합한다() {
		when(brokerPort.findOrders(any())).thenReturn(
			new BrokerOrderQueryResult.Orders(List.of(order()), "next", true));
		when(historyPort.findByBrokerOrderId("broker-order")).thenReturn(Optional.of(history("12345678")));
		when(stockPort.findStocks(any())).thenReturn(stocks());

		final var result = service.findOrders(ordersCommand());

		assertThat(result.items()).singleElement().satisfies(order -> {
			assertThat(order.clientOrderId()).isEqualTo("client-order");
			assertThat(order.name()).isEqualTo("삼성전자");
			assertThat(order.unfilledQuantity()).isEqualByComparingTo("7");
			assertThat(order.canAmend()).isTrue();
		});
		assertThat(result.nextCursor()).isEqualTo("next");
	}

	@Test
	void 목록_조회_조건과_다른_주문은_제외한다() {
		when(brokerPort.findOrders(any())).thenReturn(new BrokerOrderQueryResult.Orders(List.of(order()), null, false));
		when(stockPort.findStocks(any())).thenReturn(stocks());
		final FindStockOrderCommand.Orders command = new FindStockOrderCommand.Orders(Broker.TOSS, "12345678", 1,
			FindStockOrderCommand.OrderLifecycle.OPEN, null, null, null, StockMarket.NASDAQ,
			OrderSide.SELL, BrokerOrderStatus.FILLED, null, 20);

		assertThat(service.findOrders(command).items()).isEmpty();
	}

	@Test
	void 다른_계좌의_내부_주문이면_상세_조회_예외를_던진다() {
		when(brokerPort.findOrder(any())).thenReturn(order());
		when(historyPort.findByBrokerOrderId("broker-order")).thenReturn(Optional.of(history("87654321")));

		assertThatThrownBy(() -> service.findOrder(
			new FindStockOrderCommand.Order(Broker.TOSS, "12345678", 1, "broker-order")))
			.isInstanceOf(TradingException.class);
	}

	@Test
	void 주문_상세를_조회한다() {
		when(brokerPort.findOrder(any())).thenReturn(order());
		when(historyPort.findByBrokerOrderId("broker-order")).thenReturn(Optional.empty());
		when(stockPort.findStocks(any())).thenReturn(stocks());

		final var result = service.findOrder(
			new FindStockOrderCommand.Order(Broker.TOSS, "12345678", 1, "broker-order"));

		assertThat(result.brokerOrderId()).isEqualTo("broker-order");
		assertThat(result.updatedAt()).isEqualTo(OffsetDateTime.parse("2026-08-15T09:31:00+09:00"));
	}

	@Test
	void 주문이_없으면_종목을_조회하지_않는다() {
		when(brokerPort.findOrders(any())).thenReturn(new BrokerOrderQueryResult.Orders(List.of(), null, false));

		assertThat(service.findOrders(ordersCommand()).items()).isEmpty();
		verifyNoInteractions(stockPort);
	}

	@Test
	void 내부_이력이_없으면_내부_식별자는_null이다() {
		when(brokerPort.findOrders(any())).thenReturn(new BrokerOrderQueryResult.Orders(List.of(order()), null, false));
		when(historyPort.findByBrokerOrderId("broker-order")).thenReturn(Optional.empty());
		when(stockPort.findStocks(any())).thenReturn(stocks());

		assertThat(service.findOrders(ordersCommand()).items()).singleElement()
			.extracting("clientOrderId").isNull();
	}

	@Test
	void 종목_정보가_없으면_종목명과_시장은_null이다() {
		when(brokerPort.findOrders(any())).thenReturn(new BrokerOrderQueryResult.Orders(List.of(order()), null, false));
		when(historyPort.findByBrokerOrderId("broker-order")).thenReturn(Optional.empty());
		when(stockPort.findStocks(any())).thenReturn(new StockResult.Stocks(List.of()));
		final FindStockOrderCommand.Orders command = new FindStockOrderCommand.Orders(Broker.TOSS, "12345678", 1,
			FindStockOrderCommand.OrderLifecycle.OPEN, null, null, null, null, null, null, null, 20);

		assertThat(service.findOrders(command).items()).singleElement().satisfies(order -> {
			assertThat(order.name()).isNull();
			assertThat(order.market()).isNull();
		});
	}

	@Test
	void 취소된_주문은_취소_시각을_최종_변경_시각으로_사용한다() {
		final BrokerOrderQueryResult.Order canceled = new BrokerOrderQueryResult.Order("broker-order", "005930",
			OrderSide.BUY, OrderType.LIMIT, "DAY", BrokerOrderStatus.CANCELED, BigDecimal.TEN,
			BigDecimal.ONE, null, Currency.KRW, OffsetDateTime.parse("2026-08-15T09:30:00+09:00"),
			OffsetDateTime.parse("2026-08-15T09:32:00+09:00"), new BrokerOrderQueryResult.Execution(
			BigDecimal.ZERO, null, null, null, null, null, null));
		when(brokerPort.findOrder(any())).thenReturn(canceled);
		when(historyPort.findByBrokerOrderId("broker-order")).thenReturn(Optional.empty());
		when(stockPort.findStocks(any())).thenReturn(stocks());

		final var result = service.findOrder(
			new FindStockOrderCommand.Order(Broker.TOSS, "12345678", 1, "broker-order"));

		assertThat(result.updatedAt()).isEqualTo(OffsetDateTime.parse("2026-08-15T09:32:00+09:00"));
	}

	@Test
	void 체결과_취소가_없으면_주문_시각을_최종_변경_시각으로_사용한다() {
		final BrokerOrderQueryResult.Order pending = new BrokerOrderQueryResult.Order("broker-order", "005930",
			OrderSide.BUY, OrderType.LIMIT, "DAY", BrokerOrderStatus.PENDING, BigDecimal.TEN,
			BigDecimal.ONE, null, Currency.KRW, OffsetDateTime.parse("2026-08-15T09:30:00+09:00"), null,
			new BrokerOrderQueryResult.Execution(BigDecimal.ZERO, null, null, null, null, null, null));
		when(brokerPort.findOrder(any())).thenReturn(pending);
		when(historyPort.findByBrokerOrderId("broker-order")).thenReturn(Optional.empty());
		when(stockPort.findStocks(any())).thenReturn(stocks());

		final var result = service.findOrder(
			new FindStockOrderCommand.Order(Broker.TOSS, "12345678", 1, "broker-order"));

		assertThat(result.updatedAt()).isEqualTo(OffsetDateTime.parse("2026-08-15T09:30:00+09:00"));
	}

	private FindStockOrderCommand.Orders ordersCommand() {
		return new FindStockOrderCommand.Orders(Broker.TOSS, "12345678", 1,
			FindStockOrderCommand.OrderLifecycle.OPEN, null, null, null, StockMarket.KOSPI,
			OrderSide.BUY, BrokerOrderStatus.PARTIAL_FILLED, null, 20);
	}

	private BrokerOrderQueryResult.Order order() {
		return new BrokerOrderQueryResult.Order("broker-order", "005930", OrderSide.BUY, OrderType.LIMIT,
			"DAY", BrokerOrderStatus.PARTIAL_FILLED, BigDecimal.valueOf(70000), BigDecimal.TEN, null,
			Currency.KRW, OffsetDateTime.parse("2026-08-15T09:30:00+09:00"), null,
			new BrokerOrderQueryResult.Execution(BigDecimal.valueOf(3), BigDecimal.valueOf(69900),
				BigDecimal.valueOf(209700), BigDecimal.ONE, BigDecimal.ZERO,
				OffsetDateTime.parse("2026-08-15T09:31:00+09:00"), null));
	}

	private OrderHistoryQueryResult history(final String accountNumber) {
		return new OrderHistoryQueryResult(accountNumber, "client-order", "broker-order",
			"original-order", "broker-order", null);
	}

	private StockResult.Stocks stocks() {
		return new StockResult.Stocks(List.of(new StockResult.StockInfo("005930", "삼성전자", "Samsung",
			"KR7005930003", StockMarket.KOSPI, SecurityType.STOCK, true, StockStatus.ACTIVE, Currency.KRW,
			null, null, null, null, null)));
	}
}
