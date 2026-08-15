package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.result.BrokerOrderDetails;
import kr.ai.tomas.trading.application.result.BrokerOrderQueryResult;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;

/** 토스증권 주문 상세 응답입니다. */
public record TossOrderDetailsResponse(@JsonProperty("result") TossOrderDetails result) {
	public record TossOrderDetails(
		String orderId,
		String symbol,
		OrderSide side,
		TossOrdersResponse.TossOrderType orderType,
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
		public TossOrderDetails(
			final BrokerOrderStatus status,
			final BigDecimal quantity,
			final Execution execution
		) {
			this(null, null, null, null, null, status, null, quantity, null, null, null, null, execution);
		}

		BrokerOrderDetails toDetails() {
			return new BrokerOrderDetails(status, quantity, execution == null ? null : execution.filledQuantity());
		}

		BrokerOrderQueryResult.Order toQueryResult() {
			return new BrokerOrderQueryResult.Order(orderId, symbol, side,
				orderType == null ? null : orderType.toOrderType(), timeInForce, status, price, quantity, orderAmount,
				currency, orderedAt, canceledAt, execution.toQueryResult());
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
		public Execution(final BigDecimal filledQuantity) {
			this(filledQuantity, null, null, null, null, null, null);
		}

		BrokerOrderQueryResult.Execution toQueryResult() {
			return new BrokerOrderQueryResult.Execution(filledQuantity, averageFilledPrice, filledAmount,
				commission, tax, filledAt, settlementDate);
		}
	}
}
