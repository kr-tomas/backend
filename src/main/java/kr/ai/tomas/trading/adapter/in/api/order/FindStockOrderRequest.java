package kr.ai.tomas.trading.adapter.in.api.order;

import kr.ai.tomas.trading.application.command.FindStockOrderCommand;
import kr.ai.tomas.trading.domain.type.Broker;

public record FindStockOrderRequest(String broker, String accountNumber, int accountSequence) {
	FindStockOrderCommand.Order toCommand(final String orderId) {
		return new FindStockOrderCommand.Order(Broker.from(broker), accountNumber, accountSequence, orderId);
	}
}
