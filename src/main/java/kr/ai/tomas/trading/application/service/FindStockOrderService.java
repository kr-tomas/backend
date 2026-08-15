package kr.ai.tomas.trading.application.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.application.command.FindStockOrderCommand;
import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.port.in.FindStockOrderUseCase;
import kr.ai.tomas.trading.application.port.out.BrokerOrderQueryPort;
import kr.ai.tomas.trading.application.port.out.BrokerStockPort;
import kr.ai.tomas.trading.application.port.out.OrderHistoryQueryPort;
import kr.ai.tomas.trading.application.result.BrokerOrderQueryResult;
import kr.ai.tomas.trading.application.result.OrderHistoryQueryResult;
import kr.ai.tomas.trading.application.result.StockOrderQueryResult;
import kr.ai.tomas.trading.application.result.StockResult;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.RequiredArgsConstructor;

/** 증권사 주문과 내부 주문 관계를 합쳐 목록과 상세를 제공합니다. */
@UseCase
@RequiredArgsConstructor
public class FindStockOrderService implements FindStockOrderUseCase {
	private final BrokerOrderQueryPort brokerOrderQueryPort;
	private final OrderHistoryQueryPort orderHistoryQueryPort;
	private final BrokerStockPort brokerStockPort;

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public StockOrderQueryResult.Orders findOrders(final FindStockOrderCommand.Orders command) {
		final BrokerOrderQueryResult.Orders orders = brokerOrderQueryPort.findOrders(command);
		final Map<String, StockResult.StockInfo> stocks = findStocks(orders);
		return new StockOrderQueryResult.Orders(orders.items().stream()
			.filter(order -> matchesLocalFilters(order, command, stocks))
			.map(order -> toResult(order, findHistory(order.brokerOrderId(), command.accountNumber()), stocks))
			.toList(), orders.nextCursor(), orders.hasNext());
	}

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public StockOrderQueryResult.Order findOrder(final FindStockOrderCommand.Order command) {
		final BrokerOrderQueryResult.Order order = brokerOrderQueryPort.findOrder(command);
		final Optional<OrderHistoryQueryResult> history = orderHistoryQueryPort.findByBrokerOrderId(
			order.brokerOrderId());
		if (history.isPresent() && !history.get().accountNumber().equals(command.accountNumber())) {
			throw new TradingException(TradingErrorCode.ORDER_NOT_FOUND);
		}
		return toResult(order, history,
			findStocks(new BrokerOrderQueryResult.Orders(java.util.List.of(order), null, false)));
	}

	private Map<String, StockResult.StockInfo> findStocks(final BrokerOrderQueryResult.Orders orders) {
		if (orders.items().isEmpty()) {
			return Map.of();
		}
		return brokerStockPort.findStocks(new StockCommand.Stocks(orders.items().stream()
				.map(order -> new Symbol(order.symbol())).distinct().toList())).items().stream()
			.collect(Collectors.toMap(StockResult.StockInfo::symbol, Function.identity()));
	}

	private boolean matchesLocalFilters(
		final BrokerOrderQueryResult.Order order,
		final FindStockOrderCommand.Orders command,
		final Map<String, StockResult.StockInfo> stocks
	) {
		return (command.side() == null || command.side() == order.side())
			&& (command.orderStatus() == null || command.orderStatus() == order.status())
			&& (command.market() == null || command.market() == market(stocks, order));
	}

	private Optional<OrderHistoryQueryResult> findHistory(final String brokerOrderId, final String accountNumber) {
		return orderHistoryQueryPort.findByBrokerOrderId(brokerOrderId)
			.filter(history -> history.accountNumber().equals(accountNumber));
	}

	private StockOrderQueryResult.Order toResult(
		final BrokerOrderQueryResult.Order order,
		final Optional<OrderHistoryQueryResult> history,
		final Map<String, StockResult.StockInfo> stocks
	) {
		final StockResult.StockInfo stock = stocks.get(order.symbol());
		final BrokerOrderQueryResult.Execution execution = order.execution();
		final BigDecimal filledQuantity = execution.filledQuantity();
		return new StockOrderQueryResult.Order(history.map(OrderHistoryQueryResult::clientOrderId).orElse(null),
			order.brokerOrderId(), history.map(OrderHistoryQueryResult::originalBrokerOrderId).orElse(null),
			history.map(OrderHistoryQueryResult::amendedBrokerOrderId).orElse(null),
			history.map(OrderHistoryQueryResult::cancelledBrokerOrderId).orElse(null), order.symbol(),
			stock == null ? null : stock.name(), market(stocks, order), order.side(), order.orderType(),
			order.timeInForce(), order.price(), order.quantity(), order.orderAmount(), order.currency(),
			filledQuantity, order.quantity().subtract(filledQuantity), execution.averageFilledPrice(),
			execution.filledAmount(), execution.commission(), execution.tax(), order.status(),
			order.status().canAmend(), order.status().canCancel(), order.orderedAt(), updatedAt(order),
			execution.settlementDate());
	}

	private kr.ai.tomas.trading.domain.type.StockMarket market(
		final Map<String, StockResult.StockInfo> stocks,
		final BrokerOrderQueryResult.Order order
	) {
		final StockResult.StockInfo stock = stocks.get(order.symbol());
		return stock == null ? null : stock.market();
	}

	private OffsetDateTime updatedAt(final BrokerOrderQueryResult.Order order) {
		if (order.canceledAt() != null) {
			return order.canceledAt();
		}
		return order.execution().filledAt() == null ? order.orderedAt() : order.execution().filledAt();
	}
}
