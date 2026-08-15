package kr.ai.tomas.trading.adapter.in.api.order;

import java.math.BigDecimal;

import kr.ai.tomas.trading.application.command.CancelStockOrderCommand;
import kr.ai.tomas.trading.domain.type.Broker;

public record CancelStockOrderRequest(
	String broker,
	int accountSequenceNumber,
	BigDecimal quantity
) {
	CancelStockOrderCommand toCommand(final String orderId) {
		return new CancelStockOrderCommand(Broker.from(broker), accountSequenceNumber, orderId, quantity);
	}
}
