package kr.ai.tomas.trading.application.port.out;

import java.util.Optional;

import kr.ai.tomas.trading.application.result.OrderHistoryQueryResult;

/** 증권사 주문 식별자로 내부 주문 관계를 조회합니다. */
public interface OrderHistoryQueryPort {
	Optional<OrderHistoryQueryResult> findByBrokerOrderId(String brokerOrderId);
}
