package kr.ai.tomas.trading.adapter.out.broker.toss.marketdata;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.result.MarketDataResult;

/** 토스증권 호가 조회 응답입니다. */
public record TossOrderbookResponse(@JsonProperty("result") TossOrderbook orderbook) {
	public MarketDataResult.Orderbook toResult() {
		return new MarketDataResult.Orderbook(
			orderbook.timestamp() == null ? null : orderbook.timestamp().toInstant(),
			orderbook.currency(),
			orderbook.asks().stream().map(TossEntry::toResult).toList(),
			orderbook.bids().stream().map(TossEntry::toResult).toList()
		);
	}

	public record TossOrderbook(
		OffsetDateTime timestamp,
		Currency currency,
		List<TossEntry> asks,
		List<TossEntry> bids
	) {
	}

	public record TossEntry(BigDecimal price, BigDecimal volume) {
		MarketDataResult.Entry toResult() {
			return new MarketDataResult.Entry(price, volume);
		}
	}
}
