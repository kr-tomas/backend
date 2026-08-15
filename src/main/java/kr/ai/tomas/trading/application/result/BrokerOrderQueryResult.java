package kr.ai.tomas.trading.application.result;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;

/** 증권사에 조회한 주문 목록과 상세 결과입니다. */
public final class BrokerOrderQueryResult {
	private BrokerOrderQueryResult() {
	}

	public record Orders(List<Order> items, String nextCursor, boolean hasNext) {
		public Orders {
			items = List.copyOf(items);
		}
	}

	public record Order(
		String brokerOrderId,
		String symbol,
		OrderSide side,
		OrderType orderType,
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
	}
}
