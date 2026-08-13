package kr.ai.tomas.trading.adapter.out.broker.toss.stock;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.trading.application.result.StockResult;
import kr.ai.tomas.trading.domain.type.StockWarningType;

/** 토스증권 투자 유의 종목 조회 응답입니다. */
public record TossStockWarningsResponse(@JsonProperty("result") List<TossWarning> warnings) {
	public StockResult.Warnings toResult() {
		return new StockResult.Warnings(warnings.stream().map(TossWarning::toResult).toList());
	}

	public record TossWarning(
		StockWarningType warningType,
		String exchange,
		LocalDate startDate,
		LocalDate endDate
	) {
		StockResult.Warning toResult() {
			return new StockResult.Warning(warningType, exchange, startDate, endDate);
		}
	}
}
