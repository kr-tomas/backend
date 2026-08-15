package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import com.fasterxml.jackson.annotation.JsonInclude;

import kr.ai.tomas.trading.application.command.BrokerOrderCancellationCommand;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TossOrderCancellationRequest(String quantity) {
	static TossOrderCancellationRequest from(final BrokerOrderCancellationCommand command) {
		return new TossOrderCancellationRequest(
			command.quantity() == null ? null : command.quantity().toPlainString());
	}
}
