package kr.ai.tomas.trading.adapter.out.broker.toss.balance;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.trading.application.result.BalanceResult;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Currency;

public record TossBalanceResponse(
	@JsonProperty("result")
	TossBalance tossBalance
) {
	/**
	 * 토스증권 응답을 애플리케이션 잔액 조회 결과로 변환합니다.
	 *
	 * @return 변환된 잔액 조회 결과
	 */
	public BalanceResult toResult() {
		return new BalanceResult(
			Broker.TOSS,
			tossBalance.currency(),
			tossBalance.cashBuyingPower()
		);
	}

	public record TossBalance(
		@JsonProperty("currency")
		Currency currency,
		@JsonProperty("cashBuyingPower")
		BigDecimal cashBuyingPower
	) {
	}
}
