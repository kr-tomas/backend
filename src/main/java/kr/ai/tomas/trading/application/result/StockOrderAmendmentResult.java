package kr.ai.tomas.trading.application.result;

import java.time.Instant;

import kr.ai.tomas.trading.domain.type.OrderRequestStatus;

/** 주문 정정 접수 결과입니다. */
public record StockOrderAmendmentResult(
	String orgEventId,
	String requestId,
	String originalOrderId,
	String amendedOrderId,
	OrderRequestStatus status,
	Instant acceptedAt
) {
}
