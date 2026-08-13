package kr.ai.tomas.trading.adapter.out.broker.toss.marketdata;

import java.util.function.Function;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.application.port.out.BrokerMarketDataPort;
import kr.ai.tomas.trading.application.result.MarketDataResult;
import lombok.RequiredArgsConstructor;

/** 토스증권 시세 응답을 공통 조회 결과로 변환합니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class TossMarketDataAdapter implements BrokerMarketDataPort {
	private final TossMarketDataClient client;
	private final TossBrokerAuthTokenProvider tokenProvider;

	@Override
	public MarketDataResult.Prices findPrices(final MarketDataCommand.Prices command) {
		return withToken(token -> client.findPrices(token, command), TossPricesResponse::toResult);
	}

	@Override
	public MarketDataResult.Candles findCandles(final MarketDataCommand.Candles command) {
		return withToken(token -> client.findCandles(token, command), TossCandlesResponse::toResult);
	}

	@Override
	public MarketDataResult.Trades findTrades(final MarketDataCommand.Trades command) {
		return withToken(token -> client.findTrades(token, command), TossTradesResponse::toResult);
	}

	@Override
	public MarketDataResult.Orderbook findOrderbook(final MarketDataCommand.Orderbook command) {
		return withToken(token -> client.findOrderbook(token, command), TossOrderbookResponse::toResult);
	}

	@Override
	public MarketDataResult.PriceLimits findPriceLimits(final MarketDataCommand.PriceLimits command) {
		return withToken(token -> client.findPriceLimits(token, command), TossPriceLimitsResponse::toResult);
	}

	private <T, R> R withToken(final Function<String, T> request, final Function<T, R> mapper) {
		return mapper.apply(request.apply(tokenProvider.provider().accessToken()));
	}
}
