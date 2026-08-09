package kr.ai.tomas.trading.application.result;

import java.math.BigDecimal;
import java.util.List;

import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Currency;

public record HoldingAssetsResult(
	Broker broker,
	MoneyByCurrency totalPurchaseAmount,
	MarketValue marketValue,
	ProfitLoss profitLoss,
	DailyProfitLoss dailyProfitLoss,
	List<Holding> items
) {
	public record MoneyByCurrency(
		BigDecimal krw,
		BigDecimal usd
	) {
	}

	public record MarketValue(
		MoneyByCurrency amount,
		MoneyByCurrency amountAfterCost
	) {
	}

	public record ProfitLoss(
		MoneyByCurrency amount,
		MoneyByCurrency amountAfterCost,
		BigDecimal rate,
		BigDecimal rateAfterCost
	) {
	}

	public record DailyProfitLoss(
		MoneyByCurrency amount,
		BigDecimal rate
	) {
	}

	public record Holding(
		String symbol,
		String name,
		String marketCountry,
		Currency currency,
		BigDecimal quantity,
		BigDecimal lastPrice,
		BigDecimal averagePurchasePrice,
		HoldingMarketValue marketValue,
		HoldingProfitLoss profitLoss,
		HoldingDailyProfitLoss dailyProfitLoss,
		HoldingCost cost
	) {
	}

	public record HoldingMarketValue(
		BigDecimal purchaseAmount,
		BigDecimal amount,
		BigDecimal amountAfterCost
	) {
	}

	public record HoldingProfitLoss(
		BigDecimal amount,
		BigDecimal amountAfterCost,
		BigDecimal rate,
		BigDecimal rateAfterCost
	) {
	}

	public record HoldingDailyProfitLoss(
		BigDecimal amount,
		BigDecimal rate
	) {
	}

	public record HoldingCost(
		BigDecimal commission,
		BigDecimal tax
	) {
	}
}
