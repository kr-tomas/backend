package kr.ai.tomas.trading.adapter.out.broker.toss.account;

import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.trading.application.result.BrokerAccountResult;
import kr.ai.tomas.trading.domain.type.Broker;

public record TossAccountsResponse(
	@JsonProperty("result")
	List<TossAccount> tossAccounts
) {
	public BrokerAccountResult toResult() {
		List<String> accountNumbers = tossAccounts.stream()
			.map(TossAccount::accountNumber)
			.collect(Collectors.toList());
		return new BrokerAccountResult(
			Broker.TOSS,
			accountNumbers
		);
	}

	record TossAccount(
		@JsonProperty("accountNo")
		String accountNumber,
		@JsonProperty("accountSeq")
		int accountSequence,
		@JsonProperty("accountType")
		String accountType
	) {
	}
}