package kr.ai.tomas.trading.application.command;

import java.time.OffsetDateTime;
import java.util.List;

import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.CandleInterval;

/** 시세 정보 조회 명령 모음입니다. */
public final class MarketDataCommand {
	private static final int MAX_SYMBOL_COUNT = 200;
	private static final int MAX_CANDLE_COUNT = 200;
	private static final int MAX_TRADE_COUNT = 50;

	private MarketDataCommand() {
	}

	public record Prices(List<Symbol> symbols) {
		public Prices {
			symbols = List.copyOf(symbols);
			if (symbols.isEmpty() || symbols.size() > MAX_SYMBOL_COUNT) {
				throw new TradingException(TradingErrorCode.SYMBOL_COUNT_EXCEEDED);
			}
		}
	}

	public record Candles(
		Symbol symbol,
		CandleInterval interval,
		int count,
		OffsetDateTime before,
		boolean adjusted
	) {
		public Candles {
			if (count < 1 || count > MAX_CANDLE_COUNT) {
				throw new TradingException(TradingErrorCode.CANDLE_COUNT_EXCEEDED);
			}
		}
	}

	public record Trades(Symbol symbol, int count) {
		public Trades {
			if (count < 1 || count > MAX_TRADE_COUNT) {
				throw new TradingException(TradingErrorCode.TOSS_API_REQUEST_REJECTED);
			}
		}
	}

	public record Orderbook(Symbol symbol) {
	}

	public record PriceLimits(Symbol symbol) {
	}
}
