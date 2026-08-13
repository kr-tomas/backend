package kr.ai.tomas.trading.application.command;

import java.util.List;

import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.SecurityType;
import kr.ai.tomas.trading.domain.type.StockMarket;
import kr.ai.tomas.trading.domain.type.StockStatus;

/** 종목 정보 조회 명령 모음입니다. */
public final class StockCommand {
	private static final int MAX_SYMBOL_COUNT = 200;

	private StockCommand() {
	}

	public record Stocks(List<Symbol> symbols) {
		public Stocks {
			symbols = List.copyOf(symbols);
			if (symbols.isEmpty() || symbols.size() > MAX_SYMBOL_COUNT) {
				throw new TradingException(TradingErrorCode.SYMBOL_COUNT_EXCEEDED);
			}
		}
	}

	public record AllStocks(
		StockMarket market,
		StockStatus status,
		SecurityType securityType,
		Boolean commonShare
	) {
	}

	public record Warnings(Symbol symbol) {
	}
}
