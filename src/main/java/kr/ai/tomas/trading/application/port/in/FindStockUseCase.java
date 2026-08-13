package kr.ai.tomas.trading.application.port.in;

import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.result.StockResult;

/** 종목 기본 정보를 조회합니다. */
public interface FindStockUseCase {
	StockResult.Stocks findStocks(StockCommand.Stocks command);

	StockResult.AllStocks findAllStocks(StockCommand.AllStocks command);

	StockResult.Warnings findWarnings(StockCommand.Warnings command);
}
