package kr.ai.tomas.trading.adapter.in.api.order;

import java.time.Instant;

import kr.ai.tomas.trading.application.result.StockOrderResult;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;

public record PlaceStockOrderResponse(
	String orgEventId,
	String requestId,
	String brokerOrderId,
	OrderRequestStatus orderStatus,
	Instant acceptedAt
) {
	static PlaceStockOrderResponse from(final StockOrderResult result) {
		return new PlaceStockOrderResponse(result.orgEventId(), result.requestId(), result.brokerOrderId(),
			result.orderStatus(), result.acceptedAt());
	}
}
