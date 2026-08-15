package kr.ai.tomas.trading.application.result;

/** 내부 주문 식별자와 토스증권 주문 관계 조회 결과입니다. */
public record OrderHistoryQueryResult(
	String accountNumber,
	String clientOrderId,
	String brokerOrderId,
	String originalBrokerOrderId,
	String amendedBrokerOrderId,
	String cancelledBrokerOrderId
) {
}
