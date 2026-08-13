package kr.ai.tomas.trading.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.application.port.out.BrokerMarketDataPort;
import kr.ai.tomas.trading.application.port.out.MarketDataCachePort;
import kr.ai.tomas.trading.application.result.MarketDataResult;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.CandleInterval;

@ExtendWith(MockitoExtension.class)
class FindMarketDataServiceTest {
	@Mock
	private BrokerMarketDataPort brokerPort;
	@Mock
	private MarketDataCachePort cachePort;
	private FindMarketDataService service;

	@BeforeEach
	void setUp() {
		service = new FindMarketDataService(brokerPort, cachePort);
	}

	@Test
	void 현재가는_캐시가_없으면_외부에서_조회해_저장한다() {
		final MarketDataCommand.Prices command = new MarketDataCommand.Prices(List.of(new Symbol("AAPL")));
		final MarketDataResult.Prices expected = prices();
		when(cachePort.findPrices(command)).thenReturn(Optional.empty());
		when(brokerPort.findPrices(command)).thenReturn(expected);
		when(cachePort.savePrices(command, expected)).thenReturn(expected);

		assertThat(service.findPrices(command)).isEqualTo(expected);
		verify(cachePort).savePrices(command, expected);
	}

	@Test
	void 현재가는_캐시가_있으면_외부를_조회하지_않는다() {
		final MarketDataCommand.Prices command = new MarketDataCommand.Prices(List.of(new Symbol("AAPL")));
		final MarketDataResult.Prices expected = prices();
		when(cachePort.findPrices(command)).thenReturn(Optional.of(expected));

		assertThat(service.findPrices(command)).isEqualTo(expected);
		verifyNoInteractions(brokerPort);
	}

	@Test
	void 캔들은_캐시가_없으면_외부에서_조회해_저장한다() {
		final MarketDataCommand.Candles command = new MarketDataCommand.Candles(
			new Symbol("AAPL"), CandleInterval.DAY, 100, null, true);
		final MarketDataResult.Candles expected = new MarketDataResult.Candles(List.of(), null);
		when(cachePort.findCandles(command)).thenReturn(Optional.empty());
		when(brokerPort.findCandles(command)).thenReturn(expected);
		when(cachePort.saveCandles(command, expected)).thenReturn(expected);

		assertThat(service.findCandles(command)).isEqualTo(expected);
	}

	@Test
	void 캐시하지_않는_시세는_외부_포트에_위임한다() {
		final Symbol symbol = new Symbol("AAPL");
		final MarketDataCommand.Trades trades = new MarketDataCommand.Trades(symbol, 50);
		final MarketDataCommand.Orderbook orderbook = new MarketDataCommand.Orderbook(symbol);
		final MarketDataCommand.PriceLimits limits = new MarketDataCommand.PriceLimits(symbol);
		final MarketDataResult.Trades tradeResult = new MarketDataResult.Trades(List.of());
		final MarketDataResult.Orderbook orderbookResult = new MarketDataResult.Orderbook(
			null, Currency.USD, List.of(), List.of());
		final MarketDataResult.PriceLimits limitResult = new MarketDataResult.PriceLimits(
			Instant.EPOCH, null, null, Currency.USD);
		when(brokerPort.findTrades(trades)).thenReturn(tradeResult);
		when(brokerPort.findOrderbook(orderbook)).thenReturn(orderbookResult);
		when(brokerPort.findPriceLimits(limits)).thenReturn(limitResult);

		assertThat(service.findTrades(trades)).isEqualTo(tradeResult);
		assertThat(service.findOrderbook(orderbook)).isEqualTo(orderbookResult);
		assertThat(service.findPriceLimits(limits)).isEqualTo(limitResult);
	}

	private MarketDataResult.Prices prices() {
		return new MarketDataResult.Prices(List.of(new MarketDataResult.Price(
			"AAPL", Instant.EPOCH, new BigDecimal("185.70"), Currency.USD)));
	}
}
