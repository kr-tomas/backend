package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.result.BrokerOrderQueryResult;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;

/** 토스증권 주문 목록 응답입니다. */
public record TossOrdersResponse(Result result) {
	public record Result(List<Order> orders, String nextCursor, boolean hasNext) {
		BrokerOrderQueryResult.Orders toResult() {
			return new BrokerOrderQueryResult.Orders(orders.stream().map(Order::toResult).toList(), nextCursor,
				hasNext);
		}
	}

	public record Order(
		String orderId,
		String symbol,
		OrderSide side,
		TossOrderType orderType,
		String timeInForce,
		BrokerOrderStatus status,
		BigDecimal price,
		BigDecimal quantity,
		BigDecimal orderAmount,
		Currency currency,
		OffsetDateTime orderedAt,
		OffsetDateTime canceledAt,
		Execution execution
	) {
		BrokerOrderQueryResult.Order toResult() {
			return new BrokerOrderQueryResult.Order(orderId, symbol, side, orderType.toOrderType(), timeInForce,
				status, price, quantity, orderAmount, currency, orderedAt, canceledAt, execution.toResult());
		}
	}

	public record Execution(
		BigDecimal filledQuantity,
		BigDecimal averageFilledPrice,
		BigDecimal filledAmount,
		BigDecimal commission,
		BigDecimal tax,
		OffsetDateTime filledAt,
		LocalDate settlementDate
	) {
		BrokerOrderQueryResult.Execution toResult() {
			return new BrokerOrderQueryResult.Execution(filledQuantity, averageFilledPrice, filledAmount,
				commission, tax, filledAt, settlementDate);
		}
	}

	public enum TossOrderType {
		LIMIT,
		MARKET,
		@JsonEnumDefaultValue
		UNKNOWN;

		OrderType toOrderType() {
			return switch (this) {
				case LIMIT -> OrderType.LIMIT;
				case MARKET -> OrderType.MARKET;
				case UNKNOWN -> null;
			};
		}
	}
}
