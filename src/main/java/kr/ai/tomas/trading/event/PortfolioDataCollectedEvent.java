package kr.ai.tomas.trading.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;
import kr.ai.tomas.common.format.Currency;
import lombok.Builder;

@Builder
public record PortfolioDataCollectedEvent(
	EventTrace trace,
	String requestId,
	String reportId,
	BrokerSnapshot broker,
	Instant collectedAt,
	AccountSnapshot account,
	MoneySnapshot buyingPower,
	PortfolioSummarySnapshot summary,
	List<HoldingSnapshot> holdings
) implements TraceableEvent {
	public record AccountSnapshot(String accountNumber, int accountSequence) {
	}

	public record MoneySnapshot(BigDecimal krw, BigDecimal usd) {
	}

	@Builder
	public record PortfolioSummarySnapshot(
		MoneySnapshot totalPurchaseAmount,
		MoneySnapshot marketValue,
		MoneySnapshot profitLoss,
		BigDecimal profitRate,
		MoneySnapshot dailyProfitLoss,
		BigDecimal dailyProfitRate
	) {
	}

	@Builder
	public record HoldingSnapshot(
		String symbol,
		String name,
		String marketCountry,
		Currency currency,
		BigDecimal quantity,
		BigDecimal lastPrice,
		BigDecimal averagePurchasePrice,
		BigDecimal marketValue,
		BigDecimal profitLoss,
		BigDecimal profitRate,
		BigDecimal dailyProfitLoss,
		BigDecimal dailyProfitRate
	) {
	}
}
