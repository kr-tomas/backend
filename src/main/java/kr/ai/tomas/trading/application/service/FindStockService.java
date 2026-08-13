package kr.ai.tomas.trading.application.service;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.port.in.FindStockUseCase;
import kr.ai.tomas.trading.application.port.out.BrokerStockPort;
import kr.ai.tomas.trading.application.port.out.StockCachePort;
import kr.ai.tomas.trading.application.result.StockResult;
import lombok.RequiredArgsConstructor;

/** 종목 기본 정보와 전체 종목은 캐시 우선, 투자 유의 종목은 증권사에서 직접 조회합니다. */
@UseCase
@RequiredArgsConstructor
public class FindStockService implements FindStockUseCase {
	private final BrokerStockPort brokerStockPort;
	private final StockCachePort stockCachePort;

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public StockResult.Stocks findStocks(final StockCommand.Stocks command) {
		return stockCachePort.findStocks(command)
			.orElseGet(() -> stockCachePort.saveStocks(command, brokerStockPort.findStocks(command)));
	}

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public StockResult.AllStocks findAllStocks(final StockCommand.AllStocks command) {
		return stockCachePort.findAllStocks(command)
			.orElseGet(() -> stockCachePort.saveAllStocks(command, brokerStockPort.findAllStocks(command)));
	}

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public StockResult.Warnings findWarnings(final StockCommand.Warnings command) {
		return brokerStockPort.findWarnings(command);
	}
}
