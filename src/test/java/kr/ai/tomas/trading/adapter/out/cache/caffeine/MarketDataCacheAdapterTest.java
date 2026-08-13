package kr.ai.tomas.trading.adapter.out.cache.caffeine;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.infrastructure.cache.serializer.JacksonCacheSerializer;
import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.application.result.MarketDataResult;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.CandleInterval;
import tools.jackson.databind.ObjectMapper;

class MarketDataCacheAdapterTest {
	private final Cache<String, byte[]> prices = Caffeine.newBuilder().build();
	private final Cache<String, byte[]> minutes = Caffeine.newBuilder().build();
	private final Cache<String, byte[]> days = Caffeine.newBuilder().build();
	private final MarketDataCacheAdapter adapter = new MarketDataCacheAdapter(
		new JacksonCacheSerializer(new ObjectMapper()), prices, minutes, days);

	@Test
	void 현재가는_심볼_순서와_무관하게_캐시한다() {
		final MarketDataCommand.Prices command = new MarketDataCommand.Prices(
			List.of(new Symbol("AAPL"), new Symbol("005930")));
		final MarketDataResult.Prices result = new MarketDataResult.Prices(List.of(
			new MarketDataResult.Price("AAPL", Instant.EPOCH, new BigDecimal("185.7"), Currency.USD)));

		assertThat(adapter.findPrices(command)).isEmpty();
		assertThat(adapter.savePrices(command, result)).isEqualTo(result);
		assertThat(adapter.findPrices(new MarketDataCommand.Prices(
			List.of(new Symbol("005930"), new Symbol("AAPL"))))).contains(result);
	}

	@Test
	void 캔들_주기별_캐시를_분리한다() {
		final MarketDataResult.Candles result = new MarketDataResult.Candles(List.of(), null);
		final MarketDataCommand.Candles minute = command(CandleInterval.MINUTE);
		final MarketDataCommand.Candles day = command(CandleInterval.DAY);

		adapter.saveCandles(minute, result);
		adapter.saveCandles(day, result);

		assertThat(adapter.findCandles(minute)).contains(result);
		assertThat(adapter.findCandles(day)).contains(result);
		assertThat(minutes.estimatedSize()).isEqualTo(1);
		assertThat(days.estimatedSize()).isEqualTo(1);
	}

	private MarketDataCommand.Candles command(final CandleInterval interval) {
		return new MarketDataCommand.Candles(new Symbol("AAPL"), interval, 100, null, true);
	}
}
