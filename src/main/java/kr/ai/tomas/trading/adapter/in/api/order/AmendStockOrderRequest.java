package kr.ai.tomas.trading.adapter.in.api.order;

import java.math.BigDecimal;

import kr.ai.tomas.trading.application.command.AmendStockOrderCommand;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.OrderType;

public record AmendStockOrderRequest(
	String broker,
	int accountSequenceNumber,
	OrderType orderType,
	BigDecimal quantity,
	BigDecimal price
) {
	AmendStockOrderCommand toCommand(final String orderId) {
		return new AmendStockOrderCommand(Broker.from(broker), accountSequenceNumber,
			orderId, orderType, quantity, price);
	}
}
