package kr.ai.tomas.trading.adapter.in.api.marketdata;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.result.MarketDataResult;

public final class MarketDataResponse {
	private MarketDataResponse() {
	}

	public record Price(String symbol, Instant timestamp, BigDecimal lastPrice, Currency currency) {
		private static Price from(final MarketDataResult.Price result) {
			return new Price(result.symbol(), result.timestamp(), result.lastPrice(), result.currency());
		}
	}

	public record Prices(List<Price> items) {
		public static Prices from(final MarketDataResult.Prices result) {
			return new Prices(result.items().stream().map(Price::from).toList());
		}
	}

	public record Candle(
		Instant timestamp,
		BigDecimal openPrice,
		BigDecimal highPrice,
		BigDecimal lowPrice,
		BigDecimal closePrice,
		BigDecimal volume,
		Currency currency
	) {
		private static Candle from(final MarketDataResult.Candle result) {
			return new Candle(result.timestamp(), result.openPrice(), result.highPrice(), result.lowPrice(),
				result.closePrice(), result.volume(), result.currency());
		}
	}

	public record Candles(List<Candle> items, OffsetDateTime nextBefore) {
		public static Candles from(final MarketDataResult.Candles result) {
			return new Candles(result.items().stream().map(Candle::from).toList(), result.nextBefore());
		}
	}

	public record Trade(BigDecimal price, BigDecimal volume, Instant timestamp, Currency currency) {
		private static Trade from(final MarketDataResult.Trade result) {
			return new Trade(result.price(), result.volume(), result.timestamp(), result.currency());
		}
	}

	public record Trades(List<Trade> items) {
		public static Trades from(final MarketDataResult.Trades result) {
			return new Trades(result.items().stream().map(Trade::from).toList());
		}
	}

	public record Entry(BigDecimal price, BigDecimal volume) {
		private static Entry from(final MarketDataResult.Entry result) {
			return new Entry(result.price(), result.volume());
		}
	}

	public record Orderbook(Instant timestamp, Currency currency, List<Entry> asks, List<Entry> bids) {
		public static Orderbook from(final MarketDataResult.Orderbook result) {
			return new Orderbook(result.timestamp(), result.currency(),
				result.asks().stream().map(Entry::from).toList(),
				result.bids().stream().map(Entry::from).toList());
		}
	}

	public record PriceLimits(
		Instant timestamp,
		BigDecimal upperLimitPrice,
		BigDecimal lowerLimitPrice,
		Currency currency
	) {
		public static PriceLimits from(final MarketDataResult.PriceLimits result) {
			return new PriceLimits(result.timestamp(), result.upperLimitPrice(), result.lowerLimitPrice(),
				result.currency());
		}
	}
}
