package kr.ai.tomas.trading.adapter.out.broker.toss.stock;

import java.util.function.Function;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.port.out.BrokerStockPort;
import kr.ai.tomas.trading.application.result.StockResult;
import lombok.RequiredArgsConstructor;

/** 토스증권 종목 정보 응답을 공통 조회 결과로 변환합니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class TossStockAdapter implements BrokerStockPort {
	private final TossStockClient client;
	private final TossBrokerAuthTokenProvider tokenProvider;

	@Override
	public StockResult.Stocks findStocks(final StockCommand.Stocks command) {
		return withToken(token -> client.findStocks(token, command), TossStocksResponse::toResult);
	}

	@Override
	public StockResult.AllStocks findAllStocks(final StockCommand.AllStocks command) {
		return withToken(token -> client.findAllStocks(token, command), TossAllStocksResponse::toResult);
	}

	@Override
	public StockResult.Warnings findWarnings(final StockCommand.Warnings command) {
		return withToken(token -> client.findWarnings(token, command), TossStockWarningsResponse::toResult);
	}

	private <T, R> R withToken(final Function<String, T> request, final Function<T, R> mapper) {
		return mapper.apply(request.apply(tokenProvider.provider().accessToken()));
	}
}
