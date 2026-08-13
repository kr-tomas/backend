package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.application.result.MarketDataResult;

/** 증권사에서 종목 시세 정보를 조회합니다. */
public interface BrokerMarketDataPort {
	MarketDataResult.Prices findPrices(MarketDataCommand.Prices command);

	MarketDataResult.Candles findCandles(MarketDataCommand.Candles command);

	MarketDataResult.Trades findTrades(MarketDataCommand.Trades command);

	MarketDataResult.Orderbook findOrderbook(MarketDataCommand.Orderbook command);

	MarketDataResult.PriceLimits findPriceLimits(MarketDataCommand.PriceLimits command);
}
