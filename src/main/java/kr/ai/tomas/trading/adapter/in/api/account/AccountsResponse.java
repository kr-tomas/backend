package kr.ai.tomas.trading.adapter.in.api.account;

import java.util.List;

import kr.ai.tomas.trading.application.result.BrokerAccountsResult;

public record AccountsResponse(
	String broker,
	List<AccountResponse> accounts
) {
	/**
	 * 애플리케이션 브로커 계좌 결과를 API 응답으로 변환합니다.
	 *
	 * @param result 브로커 계좌 조회 결과
	 * @return 변환된 계좌 목록 API 응답
	 */
	public static AccountsResponse from(
		final BrokerAccountsResult result
	) {
		List<AccountResponse> accounts = result.account().stream()
			.map(AccountResponse::from)
			.toList();
		return new AccountsResponse(result.broker().code(), accounts);
	}

	public record AccountResponse(
		String accountNumber,
		int accountSequence가
	) {
		/**
		 * 애플리케이션 브로커 계좌를 API 계좌 응답으로 변환합니다.
		 *
		 * @param account 브로커 계좌 정보
		 * @return 변환된 계좌 API 응답
		 */
		private static AccountResponse from(
			final BrokerAccountsResult.BrokerAccount account
		) {
			return new AccountResponse(
				account.accountNumber(),
				account.accountSequence()
			);
		}
	}
}
