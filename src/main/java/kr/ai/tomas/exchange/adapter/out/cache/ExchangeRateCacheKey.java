package kr.ai.tomas.exchange.adapter.out.cache;

import java.math.BigDecimal;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;

/** 통화쌍과 기준금액으로 환율 캐시 항목을 구분합니다. */
public record ExchangeRateCacheKey(Currency baseCurrency, Currency quoteCurrency, BigDecimal amount) {
	public static ExchangeRateCacheKey from(final FindExchangeRateCommand command) {
		return new ExchangeRateCacheKey(
			command.baseCurrency(), command.quoteCurrency(), command.amount().stripTrailingZeros());
	}
}
