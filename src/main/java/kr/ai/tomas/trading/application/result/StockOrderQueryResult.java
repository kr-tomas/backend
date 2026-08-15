package kr.ai.tomas.trading.application.result;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;
import kr.ai.tomas.trading.domain.type.StockMarket;

/** API에 제공하는 공통 주문 목록과 상세 조회 결과입니다. */
public final class StockOrderQueryResult {
	private StockOrderQueryResult() {
	}

	public record Orders(List<Order> items, String nextCursor, boolean hasNext) {
		public Orders {
			items = List.copyOf(items);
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
	}
}
