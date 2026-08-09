package kr.ai.tomas.trading.adapter.out.broker.toss.asset;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Currency;

public record TossHoldingAssetsResponse(
	@JsonProperty("result")
	TossAssetsOverview assets
) {
	/**
	 * 토스증권 보유 주식 응답을 애플리케이션 조회 결과로 변환합니다.
	 *
	 * @return 변환된 보유 주식 조회 결과
	 */
	public HoldingAssetsResult toResult() {
		List<HoldingAssetsResult.Holding> items = assets.items().stream()
			.map(item -> new HoldingAssetsResult.Holding(
				item.symbol(),
				item.name(),
				item.marketCountry(),
				item.currency(),
				item.quantity(),
				item.lastPrice(),
				item.averagePurchasePrice(),
				new HoldingAssetsResult.HoldingMarketValue(
					item.marketValue().purchaseAmount(),
					item.marketValue().amount(),
					item.marketValue().amountAfterCost()
				),
				new HoldingAssetsResult.HoldingProfitLoss(
					item.profitLoss().amount(),
					item.profitLoss().amountAfterCost(),
					item.profitLoss().rate(),
					item.profitLoss().rateAfterCost()
				),
				new HoldingAssetsResult.HoldingDailyProfitLoss(
					item.dailyProfitLoss().amount(),
					item.dailyProfitLoss().rate()
				),
				new HoldingAssetsResult.HoldingCost(
					item.cost().commission(),
					item.cost().tax()
				)
			))
			.toList();

		return new HoldingAssetsResult(
			Broker.TOSS,
			toMoney(assets.totalPurchaseAmount()),
			new HoldingAssetsResult.MarketValue(
				toMoney(assets.marketValue().amount()),
				toMoney(assets.marketValue().amountAfterCost())
			),
			new HoldingAssetsResult.ProfitLoss(
				toMoney(assets.profitLoss().amount()),
				toMoney(assets.profitLoss().amountAfterCost()),
				assets.profitLoss().rate(),
				assets.profitLoss().rateAfterCost()
			),
			new HoldingAssetsResult.DailyProfitLoss(
				toMoney(assets.dailyProfitLoss().amount()),
				assets.dailyProfitLoss().rate()
			),
			items
		);
	}

	/**
	 * 토스증권 통화별 금액을 애플리케이션 통화별 금액으로 변환합니다.
	 *
	 * @param money 토스증권 통화별 금액
	 * @return 변환된 통화별 금액
	 */
	private HoldingAssetsResult.MoneyByCurrency toMoney(
		final TossMoneyByCurrency money
	) {
		return new HoldingAssetsResult.MoneyByCurrency(money.krw(), money.usd());
	}

	public record TossAssetsOverview(
		@JsonProperty("totalPurchaseAmount")
		TossMoneyByCurrency totalPurchaseAmount,
		@JsonProperty("marketValue")
		TossMarketValue marketValue,
		@JsonProperty("profitLoss")
		TossProfitLoss profitLoss,
		@JsonProperty("dailyProfitLoss")
		TossDailyProfitLoss dailyProfitLoss,
		@JsonProperty("items")
		List<TossHolding> items
	) {
	}

	public record TossMoneyByCurrency(
		@JsonProperty("krw")
		BigDecimal krw,
		@JsonProperty("usd")
		BigDecimal usd
	) {
	}

	public record TossMarketValue(
		@JsonProperty("amount")
		TossMoneyByCurrency amount,
		@JsonProperty("amountAfterCost")
		TossMoneyByCurrency amountAfterCost
	) {
	}

	public record TossProfitLoss(
		@JsonProperty("amount")
		TossMoneyByCurrency amount,
		@JsonProperty("amountAfterCost")
		TossMoneyByCurrency amountAfterCost,
		@JsonProperty("rate")
		BigDecimal rate,
		@JsonProperty("rateAfterCost")
		BigDecimal rateAfterCost
	) {
	}

	public record TossDailyProfitLoss(
		@JsonProperty("amount")
		TossMoneyByCurrency amount,
		@JsonProperty("rate")
		BigDecimal rate
	) {
	}

	public record TossHolding(
		@JsonProperty("symbol")
		String symbol,
		@JsonProperty("name")
		String name,
		@JsonProperty("marketCountry")
		String marketCountry,
		@JsonProperty("currency")
		Currency currency,
		@JsonProperty("quantity")
		BigDecimal quantity,
		@JsonProperty("lastPrice")
		BigDecimal lastPrice,
		@JsonProperty("averagePurchasePrice")
		BigDecimal averagePurchasePrice,
		@JsonProperty("marketValue")
		TossHoldingMarketValue marketValue,
		@JsonProperty("profitLoss")
		TossHoldingProfitLoss profitLoss,
		@JsonProperty("dailyProfitLoss")
		TossHoldingDailyProfitLoss dailyProfitLoss,
		@JsonProperty("cost")
		TossHoldingCost cost
	) {
	}

	public record TossHoldingMarketValue(
		@JsonProperty("purchaseAmount")
		BigDecimal purchaseAmount,
		@JsonProperty("amount")
		BigDecimal amount,
		@JsonProperty("amountAfterCost")
		BigDecimal amountAfterCost
	) {
	}

	public record TossHoldingProfitLoss(
		@JsonProperty("amount")
		BigDecimal amount,
		@JsonProperty("amountAfterCost")
		BigDecimal amountAfterCost,
		@JsonProperty("rate")
		BigDecimal rate,
		@JsonProperty("rateAfterCost")
		BigDecimal rateAfterCost
	) {
	}

	public record TossHoldingDailyProfitLoss(
		@JsonProperty("amount")
		BigDecimal amount,
		@JsonProperty("rate")
		BigDecimal rate
	) {
	}

	public record TossHoldingCost(
		@JsonProperty("commission")
		BigDecimal commission,
		@JsonProperty("tax")
		BigDecimal tax
	) {
	}
}
