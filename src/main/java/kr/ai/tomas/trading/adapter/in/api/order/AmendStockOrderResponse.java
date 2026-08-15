package kr.ai.tomas.trading.adapter.in.api.order;

import java.time.Instant;

import kr.ai.tomas.trading.application.result.StockOrderAmendmentResult;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import lombok.Builder;

@Builder
public record AmendStockOrderResponse(
	String orgEventId,
	String originalOrderId,
	String orderId,
	OrderRequestStatus status,
	Instant acceptedAt
) {
	static AmendStockOrderResponse from(final StockOrderAmendmentResult result) {
		return AmendStockOrderResponse.builder()
			.orgEventId(result.orgEventId())
			.originalOrderId(result.originalOrderId())
			.orderId(result.orderId())
			.status(result.status())
			.acceptedAt(result.acceptedAt())
			.build();
	}
}
