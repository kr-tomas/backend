package kr.ai.tomas.trading.adapter.in.api.order;

import java.time.Instant;

import kr.ai.tomas.trading.application.result.StockOrderResult;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import lombok.Builder;

@Builder
public record PlaceStockOrderResponse(
	String orgEventId,
	String requestId,
	String brokerOrderId,
	OrderRequestStatus orderStatus,
	Instant acceptedAt
) {
	static PlaceStockOrderResponse from(final StockOrderResult result) {
		return PlaceStockOrderResponse.builder()
			.orgEventId(result.orgEventId())
			.requestId(result.requestId())
			.brokerOrderId(result.brokerOrderId())
			.orderStatus(result.orderStatus())
			.acceptedAt(result.acceptedAt())
			.build();
	}
}
