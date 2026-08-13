package kr.ai.tomas.trading.adapter.out.broker.toss.marketdata;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.result.MarketDataResult;

/** 토스증권 캔들 조회 응답입니다. */
public record TossCandlesResponse(@JsonProperty("result") TossCandlePage page) {
	public MarketDataResult.Candles toResult() {
		return new MarketDataResult.Candles(page.candles().stream().map(TossCandle::toResult).toList(), page.nextBefore());
	}

	public record TossCandlePage(List<TossCandle> candles, OffsetDateTime nextBefore) {
	}

	public record TossCandle(
		OffsetDateTime timestamp,
		BigDecimal openPrice,
		BigDecimal highPrice,
		BigDecimal lowPrice,
		BigDecimal closePrice,
		BigDecimal volume,
		Currency currency
	) {
		MarketDataResult.Candle toResult() {
			return new MarketDataResult.Candle(
				timestamp.toInstant(), openPrice, highPrice, lowPrice, closePrice, volume, currency);
		}
	}
}
