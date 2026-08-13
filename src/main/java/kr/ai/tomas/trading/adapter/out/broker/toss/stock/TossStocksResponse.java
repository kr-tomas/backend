package kr.ai.tomas.trading.adapter.out.broker.toss.stock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.result.StockResult;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.SecurityType;
import kr.ai.tomas.trading.domain.type.StockMarket;
import kr.ai.tomas.trading.domain.type.StockStatus;

/** 토스증권 종목 기본 정보 조회 응답입니다. */
public record TossStocksResponse(@JsonProperty("result") List<TossStock> stocks) {
	public StockResult.Stocks toResult() {
		if (stocks == null || stocks.isEmpty()) {
			throw new TradingException(TradingErrorCode.STOCK_NOT_FOUND);
		}
		return new StockResult.Stocks(stocks.stream().map(TossStock::toResult).toList());
	}

	public record TossStock(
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
		TossKoreanMarketDetail koreanMarketDetail
	) {
		StockResult.StockInfo toResult() {
			return new StockResult.StockInfo(
				symbol,
				name,
				englishName,
				isinCode,
				market,
				securityType,
				isCommonShare,
				status,
				currency,
				listDate,
				delistDate,
				sharesOutstanding,
				leverageFactor,
				koreanMarketDetail == null ? null : koreanMarketDetail.toResult()
			);
		}
	}

	public record TossKoreanMarketDetail(
		boolean liquidationTrading,
		boolean nxtSupported,
		boolean krxTradingSuspended,
		Boolean nxtTradingSuspended
	) {
		StockResult.KoreanMarketDetail toResult() {
			return new StockResult.KoreanMarketDetail(
				liquidationTrading, nxtSupported, krxTradingSuspended, nxtTradingSuspended);
		}
	}
}
