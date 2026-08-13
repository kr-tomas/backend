package kr.ai.tomas.trading.adapter.out.broker.toss.marketdata;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.result.MarketDataResult;

/** 토스증권 현재가 조회 응답입니다. */
public record TossPricesResponse(@JsonProperty("result") List<TossPrice> prices) {
	public MarketDataResult.Prices toResult() {
		return new MarketDataResult.Prices(prices.stream().map(TossPrice::toResult).toList());
	}

	public record TossPrice(
		String symbol,
		OffsetDateTime timestamp,
		BigDecimal lastPrice,
		Currency currency
	) {
		MarketDataResult.Price toResult() {
			return new MarketDataResult.Price(
				symbol,
				timestamp == null ? null : timestamp.toInstant(),
				lastPrice,
				currency
			);
		}
	}
}
