package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TossOrderCancellationResponse(@JsonProperty("result") TossOrder result) {
	public record TossOrder(String orderId) {
	}
}
