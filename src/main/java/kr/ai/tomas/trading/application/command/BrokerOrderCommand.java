package kr.ai.tomas.trading.application.command;

import java.math.BigDecimal;

import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;

/** 증권사 주문 Out Port 요청입니다. */
public record BrokerOrderCommand(
	int accountSequence,
	Symbol symbol,
	OrderSide side,
	OrderType orderType,
	BigDecimal quantity,
	BigDecimal price,
	ClientOrderId clientOrderId
) {
}
