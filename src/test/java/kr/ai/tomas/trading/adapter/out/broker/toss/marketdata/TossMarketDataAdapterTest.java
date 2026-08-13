package kr.ai.tomas.trading.adapter.out.broker.toss.marketdata;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.MarketDataResult;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.CandleInterval;

@ExtendWith(MockitoExtension.class)
class TossMarketDataAdapterTest {
	private TossMarketDataAdapter adapter;
	@Mock
	private TossMarketDataClient client;
	@Mock
	private TossBrokerAuthTokenProvider tokenProvider;

	@BeforeEach
	void setUp() {
		adapter = new TossMarketDataAdapter(client, tokenProvider);
		when(tokenProvider.provider()).thenReturn(new AuthTokenResult(
			Broker.TOSS, "token", "Bearer", LocalDateTime.now().plusHours(1)));
	}

	@Test
	void 모든_시세_응답을_공통_결과로_변환한다() {
		final Symbol symbol = new Symbol("AAPL");
		final MarketDataCommand.Prices prices = new MarketDataCommand.Prices(List.of(symbol));
		final MarketDataCommand.Candles candles = new MarketDataCommand.Candles(
			symbol, CandleInterval.DAY, 100, null, true);
		final MarketDataCommand.Trades trades = new MarketDataCommand.Trades(symbol, 50);
		final MarketDataCommand.Orderbook orderbook = new MarketDataCommand.Orderbook(symbol);
		final MarketDataCommand.PriceLimits limits = new MarketDataCommand.PriceLimits(symbol);
		final TossPricesResponse pricesResponse = mock(TossPricesResponse.class);
		final TossCandlesResponse candlesResponse = mock(TossCandlesResponse.class);
		final TossTradesResponse tradesResponse = mock(TossTradesResponse.class);
		final TossOrderbookResponse orderbookResponse = mock(TossOrderbookResponse.class);
		final TossPriceLimitsResponse limitsResponse = mock(TossPriceLimitsResponse.class);
		when(client.findPrices("token", prices)).thenReturn(pricesResponse);
		when(client.findCandles("token", candles)).thenReturn(candlesResponse);
		when(client.findTrades("token", trades)).thenReturn(tradesResponse);
		when(client.findOrderbook("token", orderbook)).thenReturn(orderbookResponse);
		when(client.findPriceLimits("token", limits)).thenReturn(limitsResponse);
		when(pricesResponse.toResult()).thenReturn(mock(MarketDataResult.Prices.class));
		when(candlesResponse.toResult()).thenReturn(mock(MarketDataResult.Candles.class));
		when(tradesResponse.toResult()).thenReturn(mock(MarketDataResult.Trades.class));
		when(orderbookResponse.toResult()).thenReturn(mock(MarketDataResult.Orderbook.class));
		when(limitsResponse.toResult()).thenReturn(mock(MarketDataResult.PriceLimits.class));

		assertThat(adapter.findPrices(prices)).isSameAs(pricesResponse.toResult());
		assertThat(adapter.findCandles(candles)).isSameAs(candlesResponse.toResult());
		assertThat(adapter.findTrades(trades)).isSameAs(tradesResponse.toResult());
		assertThat(adapter.findOrderbook(orderbook)).isSameAs(orderbookResponse.toResult());
		assertThat(adapter.findPriceLimits(limits)).isSameAs(limitsResponse.toResult());
	}
}
