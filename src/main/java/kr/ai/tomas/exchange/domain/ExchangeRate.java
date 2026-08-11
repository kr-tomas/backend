package kr.ai.tomas.exchange.domain;

import java.math.BigDecimal;
import java.time.Instant;

import kr.ai.tomas.common.currency.Currency;
import lombok.Builder;

/** 두 통화 사이의 환율 조회 결과입니다. */
@Builder
public record ExchangeRate(
	Currency baseCurrency,
	Currency quoteCurrency,
	BigDecimal baseAmount,
	BigDecimal convertedAmount,
	BigDecimal rate,
	Instant quotedAt,
	String provider
) {
}
