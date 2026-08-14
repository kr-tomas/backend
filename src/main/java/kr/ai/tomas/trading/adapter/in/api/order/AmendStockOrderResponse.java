package kr.ai.tomas.trading.adapter.in.api.order;

import java.time.Instant;

import kr.ai.tomas.trading.application.result.StockOrderAmendmentResult;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import lombok.Builder;

@Builder
public record AmendStockOrderResponse(
	String orgEventId,
	String requestId,
	String originalOrderId,
	String amendedOrderId,
	OrderRequestStatus status,
	Instant acceptedAt
) {
	static AmendStockOrderResponse from(final StockOrderAmendmentResult result) {
		return AmendStockOrderResponse.builder()
			.orgEventId(result.orgEventId())
			.requestId(result.requestId())
			.originalOrderId(result.originalOrderId())
			.amendedOrderId(result.amendedOrderId())
			.status(result.status())
			.acceptedAt(result.acceptedAt())
			.build();
	}
}
