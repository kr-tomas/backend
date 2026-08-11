package kr.ai.tomas.exchange.adapter.in.api;

import java.math.BigDecimal;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;

/**
 * 환율 조회 API의 기준 통화, 상대 통화와 환산 금액을 묶습니다.
 *
 * @param baseCurrency 기준 통화
 * @param quoteCurrency 상대 통화
 * @param amount 환산할 기준 통화 금액
 */
public record ExchangeRateRequest(Currency baseCurrency, Currency quoteCurrency, BigDecimal amount) {
	public ExchangeRateRequest {
		baseCurrency = baseCurrency == null ? Currency.USD : baseCurrency;
		quoteCurrency = quoteCurrency == null ? Currency.KRW : quoteCurrency;
		amount = amount == null ? BigDecimal.ONE : amount;
	}

	/**
	 * API 요청을 환율 조회 Command로 변환합니다.
	 *
	 * @return 환율 조회 Command
	 */
	public FindExchangeRateCommand toCommand() {
		return new FindExchangeRateCommand(baseCurrency, quoteCurrency, amount);
	}
}
