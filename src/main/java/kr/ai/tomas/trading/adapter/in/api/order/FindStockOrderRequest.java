package kr.ai.tomas.trading.adapter.in.api.order;

import kr.ai.tomas.trading.application.command.FindStockOrderCommand;
import kr.ai.tomas.trading.domain.type.Broker;

public record FindStockOrderRequest(String broker, String accountNumber, int accountSequence) {
	FindStockOrderCommand.Order toCommand(final String orderId) {
		return FindStockOrderCommand.Order.builder()
			.broker(Broker.from(broker))
			.accountNumber(accountNumber)
			.accountSequence(accountSequence)
			.brokerOrderId(orderId)
			.build();
	}
}
