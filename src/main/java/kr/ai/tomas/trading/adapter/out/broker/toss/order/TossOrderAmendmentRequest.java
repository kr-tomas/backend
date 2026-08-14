package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import com.fasterxml.jackson.annotation.JsonInclude;

import kr.ai.tomas.trading.application.command.BrokerOrderAmendmentCommand;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TossOrderAmendmentRequest(String orderType, String quantity, String price) {
	static TossOrderAmendmentRequest from(final BrokerOrderAmendmentCommand command) {
		return new TossOrderAmendmentRequest(command.orderType().name(),
			command.quantity() == null ? null : command.quantity().toPlainString(),
			command.price() == null ? null : command.price().toPlainString());
	}
}
