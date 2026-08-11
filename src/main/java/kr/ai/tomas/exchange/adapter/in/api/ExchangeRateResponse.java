package kr.ai.tomas.exchange.adapter.in.api;

import java.math.BigDecimal;
import java.time.Instant;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.exchange.domain.ExchangeRate;

public record ExchangeRateResponse(
	Currency baseCurrency,
	Currency quoteCurrency,
	BigDecimal baseAmount,
	BigDecimal convertedAmount,
	BigDecimal rate,
	Instant quotedAt,
	String provider
) {
	public static ExchangeRateResponse from(final ExchangeRate rate) {
		return new ExchangeRateResponse(rate.baseCurrency(), rate.quoteCurrency(), rate.baseAmount(),
			rate.convertedAmount(), rate.rate(), rate.quotedAt(), rate.provider());
	}
}
