package kr.ai.tomas.trading.adapter.in.api.order;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.result.StockOrderQueryResult;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;
import kr.ai.tomas.trading.domain.type.StockMarket;

public final class StockOrderQueryResponse {
	private StockOrderQueryResponse() {
	}

	public record Orders(List<Order> items, String nextCursor, boolean hasNext) {
		public static Orders from(final StockOrderQueryResult.Orders result) {
			return new Orders(result.items().stream().map(Order::from).toList(), result.nextCursor(), result.hasNext());
		}
	}

	public record Order(
		String clientOrderId,
		String brokerOrderId,
		String originalBrokerOrderId,
		String amendedBrokerOrderId,
		String cancelledBrokerOrderId,
		String symbol,
		String name,
		StockMarket market,
		OrderSide side,
		OrderType orderType,
		String timeInForce,
		BigDecimal price,
		BigDecimal quantity,
		BigDecimal orderAmount,
		Currency currency,
		BigDecimal filledQuantity,
		BigDecimal unfilledQuantity,
		BigDecimal averageFilledPrice,
		BigDecimal filledAmount,
		BigDecimal commission,
		BigDecimal tax,
		BrokerOrderStatus status,
		boolean canAmend,
		boolean canCancel,
		OffsetDateTime orderedAt,
		OffsetDateTime updatedAt,
		LocalDate settlementDate
	) {
		public static Order from(final StockOrderQueryResult.Order result) {
			return new Order(result.clientOrderId(), result.brokerOrderId(), result.originalBrokerOrderId(),
				result.amendedBrokerOrderId(), result.cancelledBrokerOrderId(), result.symbol(), result.name(),
				result.market(), result.side(), result.orderType(), result.timeInForce(), result.price(),
				result.quantity(), result.orderAmount(), result.currency(), result.filledQuantity(),
				result.unfilledQuantity(), result.averageFilledPrice(), result.filledAmount(), result.commission(),
				result.tax(), result.status(), result.canAmend(), result.canCancel(), result.orderedAt(),
				result.updatedAt(), result.settlementDate());
		}
	}
}
