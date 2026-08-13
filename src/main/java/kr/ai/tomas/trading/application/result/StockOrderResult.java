package kr.ai.tomas.trading.application.result;

import java.time.Instant;

import kr.ai.tomas.trading.domain.type.OrderRequestStatus;

/** 주식 주문 접수 결과입니다. */
public record StockOrderResult(
	String orgEventId,
	String requestId,
	String brokerOrderId,
	OrderRequestStatus orderStatus,
	Instant acceptedAt
) {
}
