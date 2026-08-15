package kr.ai.tomas.trading.application.result;

/** 증권사가 반환한 주문 취소 결과입니다. */
public record BrokerOrderCancellationResult(String cancelledOrderId) {
}
