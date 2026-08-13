package kr.ai.tomas.trading.adapter.out.broker.toss.marketdata;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.result.MarketDataResult;

/** 토스증권 상·하한가 조회 응답입니다. */
public record TossPriceLimitsResponse(@JsonProperty("result") TossPriceLimits priceLimits) {
	public MarketDataResult.PriceLimits toResult() {
		return new MarketDataResult.PriceLimits(
			priceLimits.timestamp().toInstant(),
			priceLimits.upperLimitPrice(),
			priceLimits.lowerLimitPrice(),
			priceLimits.currency()
		);
	}

	public record TossPriceLimits(
		OffsetDateTime timestamp,
		BigDecimal upperLimitPrice,
		BigDecimal lowerLimitPrice,
		Currency currency
	) {
	}
}
