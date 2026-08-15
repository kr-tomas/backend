package kr.ai.tomas.trading.application.result;

import java.time.Instant;

import kr.ai.tomas.trading.domain.type.OrderRequestStatus;

/** 주문 취소 접수 결과입니다. */
public record StockOrderCancellationResult(
	String orgEventId,
	String originalOrderId,
	String orderId,
	OrderRequestStatus status,
	Instant acceptedAt
) {
}
