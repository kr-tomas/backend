package kr.ai.tomas.trading.adapter.out.broker.toss.account;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.trading.application.result.BrokerAccountsResult;
import kr.ai.tomas.trading.domain.type.Broker;

public record TossAccountsResponse(
	@JsonProperty("result")
	List<TossAccount> tossAccounts
) {
	/**
	 * 토스증권 계좌 응답을 애플리케이션 브로커 계좌 결과로 변환합니다.
	 *
	 * @return 변환된 브로커 계좌 조회 결과
	 */
	public BrokerAccountsResult toResult() {
		List<BrokerAccountsResult.BrokerAccount> accounts = tossAccounts.stream()
			.map(account -> new BrokerAccountsResult.BrokerAccount(
				account.accountNumber(),
				account.accountSequence()
			))
			.toList();

		return new BrokerAccountsResult(
			Broker.TOSS,
			accounts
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
