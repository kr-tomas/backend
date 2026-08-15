package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.trading.application.result.BrokerOrderDetails;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;

public record TossOrderDetailsResponse(@JsonProperty("result") TossOrderDetails result) {
	public record TossOrderDetails(
		BrokerOrderStatus status,
		BigDecimal quantity,
		Execution execution
	) {
		BrokerOrderDetails toResult() {
			return new BrokerOrderDetails(status, quantity,
				execution == null ? null : execution.filledQuantity());
		}
	}

	public record Execution(BigDecimal filledQuantity) {
	}
}
