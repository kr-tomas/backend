package kr.ai.tomas.account.adapter.in.api;

import java.math.BigDecimal;
import java.util.List;

import kr.ai.tomas.account.application.result.AccountResult;
import kr.ai.tomas.account.domain.type.Market;
import kr.ai.tomas.common.currency.Currency;

public record AccountResponse(
	String accountId,
	String broker,
	String accountNumber,
	String accountName,
	BigDecimal registeredAmount,
	Currency currency,
	List<VirtualAccount> virtualAccounts,
	List<Holding> holdings
) {
	/**
	 * 애플리케이션 계좌 조회 결과를 API 응답으로 변환합니다.
	 *
	 * @param result 계좌 조회 결과
	 * @return 변환된 계좌 API 응답
	 */
	public static AccountResponse from(final AccountResult result) {
		return new AccountResponse(
			result.accountId().value(),
			result.broker(),
			result.accountNumber(),
			result.accountName(),
			result.registeredAmount(),
			result.currency(),
			result.virtualAccounts().stream().map(VirtualAccount::from).toList(),
			result.holdings().stream().map(Holding::from).toList()
		);
	}

	public record VirtualAccount(
		String accountId,
		String accountNumber,
		String accountName,
		BigDecimal registeredAmount,
		Currency currency
	) {
		private static VirtualAccount from(final AccountResult.VirtualAccount virtualAccount) {
			return new VirtualAccount(
				virtualAccount.accountId().value(),
				virtualAccount.accountNumber(),
				virtualAccount.accountName(),
				virtualAccount.registeredAmount(),
				virtualAccount.currency()
			);
		}
	}

	public record Holding(
		Market market,
		String symbol,
		BigDecimal quantity,
		BigDecimal averagePrice,
		Currency currency
	) {
		private static Holding from(final AccountResult.Holding holding) {
			return new Holding(
				holding.market(),
				holding.symbol(),
				holding.quantity(),
				holding.averagePrice(),
				holding.currency()
			);
		}
	}
}
