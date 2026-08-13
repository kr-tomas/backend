package kr.ai.tomas.trading.application.result;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

import kr.ai.tomas.common.currency.Currency;

/** 국내·미국 주식에 공통으로 사용하는 시세 조회 결과 모음입니다. */
public final class MarketDataResult {
	private MarketDataResult() {
	}

	public record Price(String symbol, Instant timestamp, BigDecimal lastPrice, Currency currency) {
	}

	public record Prices(List<Price> items) {
		public Prices {
			items = List.copyOf(items);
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
	}

	public record Candles(List<Candle> items, OffsetDateTime nextBefore) {
		public Candles {
			items = List.copyOf(items);
		}
	}

	public record Trade(BigDecimal price, BigDecimal volume, Instant timestamp, Currency currency) {
	}

	public record Trades(List<Trade> items) {
		public Trades {
			items = List.copyOf(items);
		}
	}

	public record Orderbook(Instant timestamp, Currency currency, List<Entry> asks, List<Entry> bids) {
		public Orderbook {
			asks = List.copyOf(asks);
			bids = List.copyOf(bids);
		}
	}

	public record Entry(BigDecimal price, BigDecimal volume) {
	}

	public record PriceLimits(
		Instant timestamp,
		BigDecimal upperLimitPrice,
		BigDecimal lowerLimitPrice,
		Currency currency
	) {
	}
}
