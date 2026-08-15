package kr.ai.tomas.trading.application.command;

import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.Broker;

public record FindSellableQuantityCommand(
	Broker broker,
	int accountSequence,
	Symbol symbol
) {
}
