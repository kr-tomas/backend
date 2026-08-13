package kr.ai.tomas.trading.adapter.out.broker.toss.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

@Getter
@Configuration
public class TossBrokerProperties {
	@Value("${broker.toss.baseUrl:https://openapi.tossinvest.com}")
	private String baseUrl;
	@Value("${broker.toss.clientId}")
	private String clientId;
	@Value("${broker.toss.clientSecret}")
	private String clientSecret;

	@Value("${broker.toss.path.auth:/oauth2/token}")
	private String issueTokenPath;
	@Value("${broker.toss.path.accounts:/api/v1/accounts}")
	private String findAccountsPath;
	@Value("${broker.toss.path.asset.holding:/api/v1/holdings}")
	private String findAssetPath;

	@Value("${broker.toss.path.marketData.orderbook:/api/v1/orderbook}")
	private String findOrderBookPath;
	@Value("${broker.toss.path.marketData.prices:/api/v1/prices}")
	private String findPricesPath;
	@Value("${broker.toss.path.marketData.trades:/api/v1/trades}")
	private String findTradesPath;
	@Value("${broker.toss.path.marketData.priceLimits:/api/v1/price-limits}")
	private String findPriceLimitsPath;
	@Value("${broker.toss.path.marketData.candles:/api/v1/candles}")
	private String findCandlesPath;

	@Value("${broker.toss.path.stock.stocks:/api/v1/stocks}")
	private String findStocksPath;
	@Value("${broker.toss.path.stock.allStocks:/api/v1/stocks/all}")
	private String findAllStocksPath;
	@Value("${broker.toss.path.stock.warnings:/api/v1/stocks/{symbol}/warnings}")
	private String findStockWarningsPath;
	@Value("${broker.toss.path.stock.creditTrades:/api/v1/stocks/{symbol}/credit-trades}")
	private String findCreditTradesPath;
	@Value("${broker.toss.path.stock.investorTrading:/api/v1/stocks/{symbol}/investor-trading}")
	private String findStockInvestorTradingPath;
	@Value("${broker.toss.path.stock.programTrades:/api/v1/stocks/{symbol}/program-trades}")
	private String findProgramTradesPath;
	@Value("${broker.toss.path.stock.securitiesLending:/api/v1/stocks/{symbol}/securities-lending}")
	private String findSecuritiesLendingPath;
	@Value("${broker.toss.path.stock.shortSelling:/api/v1/stocks/{symbol}/short-selling}")
	private String findShortSellingPath;

	@Value("${broker.toss.path.marketInfo.exchangeRate:/api/v1/exchange-rate}")
	private String findExchangeRatePath;
	@Value("${broker.toss.path.marketInfo.marketCalendar:/api/v1/market-calendar/{marketCountry}}")
	private String findMarketCalendarPath;

	@Value("${broker.toss.path.marketIndicator.prices:/api/v1/market-indicators/prices}")
	private String findMarketIndicatorPricesPath;
	@Value("${broker.toss.path.marketIndicator.candles:/api/v1/market-indicators/{symbol}/candles}")
	private String findMarketIndicatorCandlesPath;
	@Value("${broker.toss.path.marketIndicator.investorTrading:/api/v1/market-indicators/{symbol}/investor-trading}")
	private String findMarketIndicatorInvestorTradingPath;

	@Value("${broker.toss.path.ranking:/api/v1/rankings}")
	private String findRankingsPath;

	@Value("${broker.toss.path.orderInfo.buyingPower:/api/v1/buying-power}")
	private String findBuyingPowerPath;
	@Value("${broker.toss.path.orderInfo.sellableQuantity:/api/v1/sellable-quantity}")
	private String findSellableQuantityPath;
	@Value("${broker.toss.path.orderInfo.commissions:/api/v1/commissions}")
	private String findCommissionsPath;

	@Value("${broker.toss.path.order.orders:/api/v1/orders}")
	private String orderPath;
	@Value("${broker.toss.path.order.modify:/api/v1/orders/{orderId}/modify}")
	private String modifyOrderPath;
	@Value("${broker.toss.path.order.cancel:/api/v1/orders/{orderId}/cancel}")
	private String cancelOrderPath;
	@Value("${broker.toss.path.order.detail:/api/v1/orders/{orderId}}")
	private String findOrderPath;

	@Value("${broker.toss.path.conditionalOrder.orders:/api/v1/conditional-orders}")
	private String conditionalOrderPath;
	@Value("${broker.toss.path.conditionalOrder.modify:/api/v1/conditional-orders/{conditionalOrderId}/modify}")
	private String modifyConditionalOrderPath;
	@Value("${broker.toss.path.conditionalOrder.detail:/api/v1/conditional-orders/{conditionalOrderId}}")
	private String findConditionalOrderPath;
}
