package kr.ai.tomas.trading.application.command;

import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Currency;

public record FindBalanceCommand(
	Broker broker,
	int accountSequence,
	Currency currency
) {
}
