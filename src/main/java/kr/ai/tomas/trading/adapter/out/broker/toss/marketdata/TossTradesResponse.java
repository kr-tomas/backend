package kr.ai.tomas.trading.adapter.out.broker.toss.marketdata;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.result.MarketDataResult;

/** 토스증권 최근 체결 조회 응답입니다. */
public record TossTradesResponse(@JsonProperty("result") List<TossTrade> trades) {
	public MarketDataResult.Trades toResult() {
		return new MarketDataResult.Trades(trades.stream().map(TossTrade::toResult).toList());
	}

	public record TossTrade(BigDecimal price, BigDecimal volume, OffsetDateTime timestamp, Currency currency) {
		MarketDataResult.Trade toResult() {
			return new MarketDataResult.Trade(price, volume, timestamp.toInstant(), currency);
		}
	}
}
