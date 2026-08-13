package kr.ai.tomas.trading.application.port.out;

import java.util.Optional;

import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.application.result.MarketDataResult;

/** 호출량이 많은 현재가와 캔들 조회 결과를 캐시합니다. */
public interface MarketDataCachePort {
	Optional<MarketDataResult.Prices> findPrices(MarketDataCommand.Prices command);

	MarketDataResult.Prices savePrices(MarketDataCommand.Prices command, MarketDataResult.Prices result);

	Optional<MarketDataResult.Candles> findCandles(MarketDataCommand.Candles command);

	MarketDataResult.Candles saveCandles(MarketDataCommand.Candles command, MarketDataResult.Candles result);
}
