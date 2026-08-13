package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.result.StockResult;

/** 증권사에서 종목 정보를 조회합니다. */
public interface BrokerStockPort {
	StockResult.Stocks findStocks(StockCommand.Stocks command);

	StockResult.AllStocks findAllStocks(StockCommand.AllStocks command);

	StockResult.Warnings findWarnings(StockCommand.Warnings command);
}
