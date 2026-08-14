package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import com.fasterxml.jackson.annotation.JsonInclude;

import kr.ai.tomas.trading.application.command.BrokerOrderCommand;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TossOrderRequest(
	String clientOrderId,
	String symbol,
	String side,
	String orderType,
	String quantity,
	String price
) {
	static TossOrderRequest from(final BrokerOrderCommand command) {
		return new TossOrderRequest(command.clientOrderId().value(), command.symbol().value(),
			command.side().name(), command.orderType().name(), command.quantity().toPlainString(),
			command.price() == null ? null : command.price().toPlainString());
	}
}
