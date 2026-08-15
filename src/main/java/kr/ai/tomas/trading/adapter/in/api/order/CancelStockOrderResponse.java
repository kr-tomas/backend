package kr.ai.tomas.trading.adapter.in.api.order;

import java.time.Instant;

import kr.ai.tomas.trading.application.result.StockOrderCancellationResult;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import lombok.Builder;

@Builder
public record CancelStockOrderResponse(
	String orgEventId,
	String originalOrderId,
	String orderId,
	OrderRequestStatus status,
	Instant acceptedAt
) {
	static CancelStockOrderResponse from(final StockOrderCancellationResult result) {
		return CancelStockOrderResponse.builder()
			.orgEventId(result.orgEventId())
			.originalOrderId(result.originalOrderId())
			.orderId(result.orderId())
			.status(result.status())
			.acceptedAt(result.acceptedAt())
			.build();
	}
}
