package kr.ai.tomas.trading.application.command;

import kr.ai.tomas.trading.domain.type.Broker;

public record FindAccountsCommand(
	Broker broker
) {
}