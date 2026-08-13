package kr.ai.tomas.trading.adapter.out.broker.toss.stock;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.trading.application.result.StockResult;
import kr.ai.tomas.trading.domain.type.SecurityType;

/** 토스증권 전체 상장 종목 조회 응답입니다. */
public record TossAllStocksResponse(@JsonProperty("result") List<TossListedStock> stocks) {
	public StockResult.AllStocks toResult() {
		return new StockResult.AllStocks(stocks.stream().map(TossListedStock::toResult).toList());
	}

	public record TossListedStock(
		String symbol,
		String name,
		SecurityType securityType,
		boolean isCommonShare,
		String isinCode
	) {
		StockResult.ListedStock toResult() {
			return new StockResult.ListedStock(symbol, name, securityType, isCommonShare, isinCode);
		}
	}
}
