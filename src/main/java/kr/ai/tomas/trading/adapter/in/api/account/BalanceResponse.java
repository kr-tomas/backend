package kr.ai.tomas.trading.adapter.in.api.account;

import java.math.BigDecimal;

import kr.ai.tomas.trading.application.result.BalanceResult;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Currency;

public record BalanceResponse(
	Broker broker,
	Currency currency,
	BigDecimal cashBuyingPower
) {
	/**
	 * 애플리케이션 잔액 조회 결과를 API 응답으로 변환합니다.
	 *
	 * @param result 잔액 조회 결과
	 * @return 변환된 API 응답
	 */
	public static BalanceResponse from(
		final BalanceResult result
	) {
		return new BalanceResponse(
			result.broker(),
			result.currency(),
			result.cashBuyingPower()
		);
	}
}
