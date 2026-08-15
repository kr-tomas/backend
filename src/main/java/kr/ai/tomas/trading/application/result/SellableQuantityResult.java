package kr.ai.tomas.trading.application.result;

import java.math.BigDecimal;

import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.Broker;

public record SellableQuantityResult(
	Broker broker,
	Symbol symbol,
	BigDecimal sellableQuantity
) {
}
