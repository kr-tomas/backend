package kr.ai.tomas.trading.adapter.in.api.account;

import java.math.BigDecimal;
import java.util.List;

import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import kr.ai.tomas.trading.domain.type.Currency;

public record HoldingsResponse(
	String broker,
	MoneyByCurrencyResponse totalPurchaseAmount,
	MarketValueResponse marketValue,
	ProfitLossResponse profitLoss,
	DailyProfitLossResponse dailyProfitLoss,
	List<HoldingResponse> items
) {
	/**
	 * 애플리케이션 보유 주식 조회 결과를 API 응답으로 변환합니다.
	 *
	 * @param result 보유 주식 조회 결과
	 * @return 변환된 API 응답
	 */
	public static HoldingsResponse from(
		final HoldingAssetsResult result
	) {
		return new HoldingsResponse(
			result.broker().code(),
			MoneyByCurrencyResponse.from(result.totalPurchaseAmount()),
			MarketValueResponse.from(result.marketValue()),
			ProfitLossResponse.from(result.profitLoss()),
			DailyProfitLossResponse.from(result.dailyProfitLoss()),
			result.items().stream()
				.map(HoldingResponse::from)
				.toList()
		);
	}

	public record MoneyByCurrencyResponse(
		BigDecimal krw,
		BigDecimal usd
	) {
		/**
		 * 애플리케이션 통화별 금액을 API 응답으로 변환합니다.
		 *
		 * @param money 통화별 금액
		 * @return 변환된 통화별 금액 응답
		 */
		private static MoneyByCurrencyResponse from(
			final HoldingAssetsResult.MoneyByCurrency money
		) {
			return new MoneyByCurrencyResponse(money.krw(), money.usd());
		}
	}

	public record MarketValueResponse(
		MoneyByCurrencyResponse amount,
		MoneyByCurrencyResponse amountAfterCost
	) {
		/**
		 * 애플리케이션 평가금액을 API 응답으로 변환합니다.
		 *
		 * @param marketValue 평가금액
		 * @return 변환된 평가금액 응답
		 */
		private static MarketValueResponse from(
			final HoldingAssetsResult.MarketValue marketValue
		) {
			return new MarketValueResponse(
				MoneyByCurrencyResponse.from(marketValue.amount()),
				MoneyByCurrencyResponse.from(marketValue.amountAfterCost())
			);
		}
	}

	public record ProfitLossResponse(
		MoneyByCurrencyResponse amount,
		MoneyByCurrencyResponse amountAfterCost,
		BigDecimal rate,
		BigDecimal rateAfterCost
	) {
		/**
		 * 애플리케이션 손익 정보를 API 응답으로 변환합니다.
		 *
		 * @param profitLoss 손익 정보
		 * @return 변환된 손익 응답
		 */
		private static ProfitLossResponse from(
			final HoldingAssetsResult.ProfitLoss profitLoss
		) {
			return new ProfitLossResponse(
				MoneyByCurrencyResponse.from(profitLoss.amount()),
				MoneyByCurrencyResponse.from(profitLoss.amountAfterCost()),
				profitLoss.rate(),
				profitLoss.rateAfterCost()
			);
		}
	}

	public record DailyProfitLossResponse(
		MoneyByCurrencyResponse amount,
		BigDecimal rate
	) {
		/**
		 * 애플리케이션 당일 손익 정보를 API 응답으로 변환합니다.
		 *
		 * @param dailyProfitLoss 당일 손익 정보
		 * @return 변환된 당일 손익 응답
		 */
		private static DailyProfitLossResponse from(
			final HoldingAssetsResult.DailyProfitLoss dailyProfitLoss
		) {
			return new DailyProfitLossResponse(
				MoneyByCurrencyResponse.from(dailyProfitLoss.amount()),
				dailyProfitLoss.rate()
			);
		}
	}

	public record HoldingResponse(
		String symbol,
		String name,
		String marketCountry,
		Currency currency,
		BigDecimal quantity,
		BigDecimal lastPrice,
		BigDecimal averagePurchasePrice,
		HoldingMarketValueResponse marketValue,
		HoldingProfitLossResponse profitLoss,
		HoldingDailyProfitLossResponse dailyProfitLoss,
		HoldingCostResponse cost
	) {
		/**
		 * 애플리케이션 보유 종목을 API 응답으로 변환합니다.
		 *
		 * @param holding 보유 종목 정보
		 * @return 변환된 보유 종목 응답
		 */
		private static HoldingResponse from(
			final HoldingAssetsResult.Holding holding
		) {
			return new HoldingResponse(
				holding.symbol(),
				holding.name(),
				holding.marketCountry(),
				holding.currency(),
				holding.quantity(),
				holding.lastPrice(),
				holding.averagePurchasePrice(),
				HoldingMarketValueResponse.from(holding.marketValue()),
				HoldingProfitLossResponse.from(holding.profitLoss()),
				HoldingDailyProfitLossResponse.from(holding.dailyProfitLoss()),
				HoldingCostResponse.from(holding.cost())
			);
		}
	}

	public record HoldingMarketValueResponse(
		BigDecimal purchaseAmount,
		BigDecimal amount,
		BigDecimal amountAfterCost
	) {
		/**
		 * 애플리케이션 종목 평가금액을 API 응답으로 변환합니다.
		 *
		 * @param marketValue 종목 평가금액
		 * @return 변환된 종목 평가금액 응답
		 */
		private static HoldingMarketValueResponse from(
			final HoldingAssetsResult.HoldingMarketValue marketValue
		) {
			return new HoldingMarketValueResponse(
				marketValue.purchaseAmount(),
				marketValue.amount(),
				marketValue.amountAfterCost()
			);
		}
	}

	public record HoldingProfitLossResponse(
		BigDecimal amount,
		BigDecimal amountAfterCost,
		BigDecimal rate,
		BigDecimal rateAfterCost
	) {
		/**
		 * 애플리케이션 종목 손익을 API 응답으로 변환합니다.
		 *
		 * @param profitLoss 종목 손익 정보
		 * @return 변환된 종목 손익 응답
		 */
		private static HoldingProfitLossResponse from(
			final HoldingAssetsResult.HoldingProfitLoss profitLoss
		) {
			return new HoldingProfitLossResponse(
				profitLoss.amount(),
				profitLoss.amountAfterCost(),
				profitLoss.rate(),
				profitLoss.rateAfterCost()
			);
		}
	}

	public record HoldingDailyProfitLossResponse(
		BigDecimal amount,
		BigDecimal rate
	) {
		/**
		 * 애플리케이션 종목 당일 손익을 API 응답으로 변환합니다.
		 *
		 * @param dailyProfitLoss 종목 당일 손익 정보
		 * @return 변환된 종목 당일 손익 응답
		 */
		private static HoldingDailyProfitLossResponse from(
			final HoldingAssetsResult.HoldingDailyProfitLoss dailyProfitLoss
		) {
			return new HoldingDailyProfitLossResponse(
				dailyProfitLoss.amount(),
				dailyProfitLoss.rate()
			);
		}
	}

	public record HoldingCostResponse(
		BigDecimal commission,
		BigDecimal tax
	) {
		/**
		 * 애플리케이션 종목 비용을 API 응답으로 변환합니다.
		 *
		 * @param cost 종목 비용 정보
		 * @return 변환된 종목 비용 응답
		 */
		private static HoldingCostResponse from(
			final HoldingAssetsResult.HoldingCost cost
		) {
			return new HoldingCostResponse(cost.commission(), cost.tax());
		}
	}
}
