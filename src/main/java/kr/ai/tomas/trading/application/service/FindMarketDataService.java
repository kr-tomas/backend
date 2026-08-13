package kr.ai.tomas.trading.application.service;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.application.port.in.FindMarketDataUseCase;
import kr.ai.tomas.trading.application.port.out.BrokerMarketDataPort;
import kr.ai.tomas.trading.application.port.out.MarketDataCachePort;
import kr.ai.tomas.trading.application.result.MarketDataResult;
import lombok.RequiredArgsConstructor;

/** 현재가·캔들은 캐시 우선, 나머지 시세는 증권사에서 직접 조회합니다. */
@UseCase
@RequiredArgsConstructor
public class FindMarketDataService implements FindMarketDataUseCase {
	private final BrokerMarketDataPort brokerMarketDataPort;
	private final MarketDataCachePort marketDataCachePort;

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public MarketDataResult.Prices findPrices(final MarketDataCommand.Prices command) {
		return marketDataCachePort.findPrices(command)
			.orElseGet(() -> marketDataCachePort.savePrices(command, brokerMarketDataPort.findPrices(command)));
	}

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public MarketDataResult.Candles findCandles(final MarketDataCommand.Candles command) {
		return marketDataCachePort.findCandles(command)
			.orElseGet(() -> marketDataCachePort.saveCandles(command, brokerMarketDataPort.findCandles(command)));
	}

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public MarketDataResult.Trades findTrades(final MarketDataCommand.Trades command) {
		return brokerMarketDataPort.findTrades(command);
	}

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public MarketDataResult.Orderbook findOrderbook(final MarketDataCommand.Orderbook command) {
		return brokerMarketDataPort.findOrderbook(command);
	}

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public MarketDataResult.PriceLimits findPriceLimits(final MarketDataCommand.PriceLimits command) {
		return brokerMarketDataPort.findPriceLimits(command);
	}
}
