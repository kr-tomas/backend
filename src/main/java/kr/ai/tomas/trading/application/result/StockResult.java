package kr.ai.tomas.trading.application.result;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.domain.type.SecurityType;
import kr.ai.tomas.trading.domain.type.StockMarket;
import kr.ai.tomas.trading.domain.type.StockStatus;
import kr.ai.tomas.trading.domain.type.StockWarningType;

/** 종목 정보 조회 결과 모음입니다. */
public final class StockResult {
	private StockResult() {
	}

	public record KoreanMarketDetail(
		boolean liquidationTrading,
		boolean nxtSupported,
		boolean krxTradingSuspended,
		Boolean nxtTradingSuspended
	) {
	}

	public record StockInfo(
		String symbol,
		String name,
		String englishName,
		String isinCode,
		StockMarket market,
		SecurityType securityType,
		boolean isCommonShare,
		StockStatus status,
		Currency currency,
		LocalDate listDate,
		LocalDate delistDate,
		BigDecimal sharesOutstanding,
		BigDecimal leverageFactor,
		KoreanMarketDetail koreanMarketDetail
	) {
	}

	public record Stocks(List<StockInfo> items) {
		public Stocks {
			items = List.copyOf(items);
		}
	}

	public record ListedStock(
		String symbol,
		String name,
		SecurityType securityType,
		boolean isCommonShare,
		String isinCode
	) {
	}

	public record AllStocks(List<ListedStock> items) {
		public AllStocks {
			items = List.copyOf(items);
		}
	}

	public record Warning(
		StockWarningType warningType,
		String exchange,
		LocalDate startDate,
		LocalDate endDate
	) {
	}

	public record Warnings(List<Warning> items) {
		public Warnings {
			items = List.copyOf(items);
		}
	}
}
