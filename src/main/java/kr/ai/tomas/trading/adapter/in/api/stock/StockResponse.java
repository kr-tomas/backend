package kr.ai.tomas.trading.adapter.in.api.stock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.result.StockResult;
import kr.ai.tomas.trading.domain.type.SecurityType;
import kr.ai.tomas.trading.domain.type.StockMarket;
import kr.ai.tomas.trading.domain.type.StockStatus;
import kr.ai.tomas.trading.domain.type.StockWarningType;

public final class StockResponse {
	private StockResponse() {
	}

	public record KoreanMarketDetail(
		boolean liquidationTrading,
		boolean nxtSupported,
		boolean krxTradingSuspended,
		Boolean nxtTradingSuspended
	) {
		private static KoreanMarketDetail from(final StockResult.KoreanMarketDetail result) {
			return new KoreanMarketDetail(result.liquidationTrading(), result.nxtSupported(),
				result.krxTradingSuspended(), result.nxtTradingSuspended());
		}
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
		private static StockInfo from(final StockResult.StockInfo result) {
			return new StockInfo(result.symbol(), result.name(), result.englishName(), result.isinCode(),
				result.market(), result.securityType(), result.isCommonShare(), result.status(), result.currency(),
				result.listDate(), result.delistDate(), result.sharesOutstanding(), result.leverageFactor(),
				result.koreanMarketDetail() == null ? null : KoreanMarketDetail.from(result.koreanMarketDetail()));
		}
	}

	public record Stocks(List<StockInfo> items) {
		public static Stocks from(final StockResult.Stocks result) {
			return new Stocks(result.items().stream().map(StockInfo::from).toList());
		}
	}

	public record ListedStock(
		String symbol,
		String name,
		SecurityType securityType,
		boolean isCommonShare,
		String isinCode
	) {
		private static ListedStock from(final StockResult.ListedStock result) {
			return new ListedStock(result.symbol(), result.name(), result.securityType(), result.isCommonShare(),
				result.isinCode());
		}
	}

	public record AllStocks(List<ListedStock> items) {
		public static AllStocks from(final StockResult.AllStocks result) {
			return new AllStocks(result.items().stream().map(ListedStock::from).toList());
		}
	}

	public record Warning(StockWarningType warningType, String exchange, LocalDate startDate, LocalDate endDate) {
		private static Warning from(final StockResult.Warning result) {
			return new Warning(result.warningType(), result.exchange(), result.startDate(), result.endDate());
		}
	}

	public record Warnings(List<Warning> items) {
		public static Warnings from(final StockResult.Warnings result) {
			return new Warnings(result.items().stream().map(Warning::from).toList());
		}
	}
}
