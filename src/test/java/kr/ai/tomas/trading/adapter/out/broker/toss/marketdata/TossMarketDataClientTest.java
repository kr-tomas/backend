package kr.ai.tomas.trading.adapter.out.broker.toss.marketdata;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.trading.adapter.out.broker.toss.TossApiExecutor;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossRequestFactory;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;
import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.CandleInterval;

@ExtendWith(MockitoExtension.class)
class TossMarketDataClientTest {
	private static final String BASE_URL = "https://openapi.tossinvest.com";
	private TossMarketDataClient client;
	@Mock
	private RestTemplate restTemplate;
	@Mock
	private TossBrokerProperties properties;
	@Spy
	private TossRequestFactory requestFactory = new TossRequestFactory();
	@Spy
	private TossApiExecutor apiExecutor = new TossApiExecutor(new TossErrorTranslator());

	@BeforeEach
	void setUp() {
		client = new TossMarketDataClient(restTemplate, properties, requestFactory, apiExecutor);
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
	}

	@Test
	void 현재가를_다건_조회한다() {
		when(properties.getFindPricesPath()).thenReturn("/api/v1/prices");
		final TossPricesResponse expected = mock(TossPricesResponse.class);
		stub("/api/v1/prices?symbols=005930,AAPL", expected, TossPricesResponse.class);

		assertThat(client.findPrices("token", new MarketDataCommand.Prices(
			List.of(new Symbol("005930"), new Symbol("AAPL"))))).isSameAs(expected);
	}

	@Test
	void 캔들을_페이지_조건과_함께_조회한다() {
		when(properties.getFindCandlesPath()).thenReturn("/api/v1/candles");
		final TossCandlesResponse expected = mock(TossCandlesResponse.class);
		final OffsetDateTime before = OffsetDateTime.parse("2026-03-25T09:00:00+09:00");
		stub("/api/v1/candles?symbol=005930&interval=1m&count=100&adjusted=true&before=2026-03-25T09:00%2B09:00",
			expected, TossCandlesResponse.class);

		assertThat(client.findCandles("token", new MarketDataCommand.Candles(
			new Symbol("005930"), CandleInterval.MINUTE, 100, before, true))).isSameAs(expected);
	}

	@Test
	void 캔들_이전시각이_없으면_before를_전달하지_않는다() {
		when(properties.getFindCandlesPath()).thenReturn("/api/v1/candles");
		final TossCandlesResponse expected = mock(TossCandlesResponse.class);
		stub("/api/v1/candles?symbol=005930&interval=1m&count=100&adjusted=true",
			expected, TossCandlesResponse.class);

		assertThat(client.findCandles("token", new MarketDataCommand.Candles(
			new Symbol("005930"), CandleInterval.MINUTE, 100, null, true))).isSameAs(expected);
	}

	@Test
	void 체결_호가_가격제한을_조회한다() {
		when(properties.getFindTradesPath()).thenReturn("/api/v1/trades");
		when(properties.getFindOrderBookPath()).thenReturn("/api/v1/orderbook");
		when(properties.getFindPriceLimitsPath()).thenReturn("/api/v1/price-limits");
		final Symbol symbol = new Symbol("AAPL");
		final TossTradesResponse trades = mock(TossTradesResponse.class);
		final TossOrderbookResponse orderbook = mock(TossOrderbookResponse.class);
		final TossPriceLimitsResponse limits = mock(TossPriceLimitsResponse.class);
		stub("/api/v1/trades?symbol=AAPL&count=50", trades, TossTradesResponse.class);
		stub("/api/v1/orderbook?symbol=AAPL", orderbook, TossOrderbookResponse.class);
		stub("/api/v1/price-limits?symbol=AAPL", limits, TossPriceLimitsResponse.class);

		assertThat(client.findTrades("token", new MarketDataCommand.Trades(symbol, 50))).isSameAs(trades);
		assertThat(client.findOrderbook("token", new MarketDataCommand.Orderbook(symbol))).isSameAs(orderbook);
		assertThat(client.findPriceLimits("token", new MarketDataCommand.PriceLimits(symbol))).isSameAs(limits);
	}

	private <T> void stub(final String path, final T response, final Class<T> type) {
		when(restTemplate.exchange(
			eq(BASE_URL + path), eq(HttpMethod.GET), any(HttpEntity.class), eq(type)
		)).thenReturn(ResponseEntity.ok(response));
	}
}
