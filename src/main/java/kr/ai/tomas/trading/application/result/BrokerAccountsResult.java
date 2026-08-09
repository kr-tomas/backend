package kr.ai.tomas.trading.application.result;

import java.util.List;

import kr.ai.tomas.trading.domain.type.Broker;

public record BrokerAccountsResult(
	Broker broker,
	List<BrokerAccount> account
) {
	public record BrokerAccount(
		String accountNumber,
		int accountSequence
	) {
	}
}
