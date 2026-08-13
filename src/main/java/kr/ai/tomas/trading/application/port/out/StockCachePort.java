package kr.ai.tomas.trading.application.port.out;

import java.util.Optional;

import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.result.StockResult;

/** 호출량이 많은 종목 기본 정보와 전체 종목 조회 결과를 캐시합니다. */
public interface StockCachePort {
	Optional<StockResult.Stocks> findStocks(StockCommand.Stocks command);

	StockResult.Stocks saveStocks(StockCommand.Stocks command, StockResult.Stocks result);

	Optional<StockResult.AllStocks> findAllStocks(StockCommand.AllStocks command);

	StockResult.AllStocks saveAllStocks(StockCommand.AllStocks command, StockResult.AllStocks result);
}
