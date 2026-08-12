package kr.ai.tomas.trading.adapter.out.broker.toss.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

@Getter
@Configuration
public class TossBrokerProperties {
	@Value("${toss.baseUrl:https://openapi.tossinvest.com}")
	private String baseUrl;
	@Value("${toss.clientId}")
	private String clientId;
	@Value("${toss.clientSecret}")
	private String clientSecret;

	@Value("${toss.order.enabled:false}")
	private boolean orderEnabled;

	@Value("${toss.path.auth:/oauth2/token}")
	private String issueTokenPath;
	@Value("${toss.path.accounts:/api/v1/accounts}")
	private String findAccountsPath;
	@Value("${toss.path.asset.holding:/api/v1/holdings}")
	private String findAssetPath;

	@Value("${toss.path.marketData.orderbook:/api/v1/orderbook}")
	private String findOrderBookPath;
	@Value("${toss.path.marketData.prices:/api/v1/prices}")
	private String findPricesPath;
	@Value("${toss.path.marketData.trades:/api/v1/trades}")
	private String findTradesPath;
	@Value("${toss.path.marketData.priceLimits:/api/v1/price-limits}")
	private String findPriceLimitsPath;
	@Value("${toss.path.marketData.candles:/api/v1/candles}")
	private String findCandlesPath;

	@Value("${toss.path.stock.stocks:/api/v1/stocks}")
	private String findStocksPath;
	@Value("${toss.path.stock.allStocks:/api/v1/stocks/all}")
	private String findAllStocksPath;
	@Value("${toss.path.stock.warnings:/api/v1/stocks/{symbol}/warnings}")
	private String findStockWarningsPath;
	@Value("${toss.path.stock.creditTrades:/api/v1/stocks/{symbol}/credit-trades}")
	private String findCreditTradesPath;
	@Value("${toss.path.stock.investorTrading:/api/v1/stocks/{symbol}/investor-trading}")
	private String findStockInvestorTradingPath;
	@Value("${toss.path.stock.programTrades:/api/v1/stocks/{symbol}/program-trades}")
	private String findProgramTradesPath;
	@Value("${toss.path.stock.securitiesLending:/api/v1/stocks/{symbol}/securities-lending}")
	private String findSecuritiesLendingPath;
	@Value("${toss.path.stock.shortSelling:/api/v1/stocks/{symbol}/short-selling}")
	private String findShortSellingPath;

	@Value("${toss.path.marketInfo.exchangeRate:/api/v1/exchange-rate}")
	private String findExchangeRatePath;
	@Value("${toss.path.marketInfo.marketCalendar:/api/v1/market-calendar/{marketCountry}}")
	private String findMarketCalendarPath;

	@Value("${toss.path.marketIndicator.prices:/api/v1/market-indicators/prices}")
	private String findMarketIndicatorPricesPath;
	@Value("${toss.path.marketIndicator.candles:/api/v1/market-indicators/{symbol}/candles}")
	private String findMarketIndicatorCandlesPath;
	@Value("${toss.path.marketIndicator.investorTrading:/api/v1/market-indicators/{symbol}/investor-trading}")
	private String findMarketIndicatorInvestorTradingPath;

	@Value("${toss.path.ranking:/api/v1/rankings}")
	private String findRankingsPath;

	@Value("${toss.path.orderInfo.buyingPower:/api/v1/buying-power}")
	private String findBuyingPowerPath;
	@Value("${toss.path.orderInfo.sellableQuantity:/api/v1/sellable-quantity}")
	private String findSellableQuantityPath;
	@Value("${toss.path.orderInfo.commissions:/api/v1/commissions}")
	private String findCommissionsPath;

	@Value("${toss.path.order.orders:/api/v1/orders}")
	private String orderPath;
	@Value("${toss.path.order.modify:/api/v1/orders/{orderId}/modify}")
	private String modifyOrderPath;
	@Value("${toss.path.order.cancel:/api/v1/orders/{orderId}/cancel}")
	private String cancelOrderPath;
	@Value("${toss.path.order.detail:/api/v1/orders/{orderId}}")
	private String findOrderPath;

	@Value("${toss.path.conditionalOrder.orders:/api/v1/conditional-orders}")
	private String conditionalOrderPath;
	@Value("${toss.path.conditionalOrder.modify:/api/v1/conditional-orders/{conditionalOrderId}/modify}")
	private String modifyConditionalOrderPath;
	@Value("${toss.path.conditionalOrder.detail:/api/v1/conditional-orders/{conditionalOrderId}}")
	private String findConditionalOrderPath;
}
