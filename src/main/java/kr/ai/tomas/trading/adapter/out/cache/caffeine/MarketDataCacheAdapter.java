package kr.ai.tomas.trading.adapter.out.cache.caffeine;

import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Qualifier;

import com.github.benmanes.caffeine.cache.Cache;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.infrastructure.CacheSerializer;
import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.application.port.out.MarketDataCachePort;
import kr.ai.tomas.trading.application.result.MarketDataResult;
import kr.ai.tomas.trading.domain.Symbol;

/** 현재가와 캔들 조회 결과를 짧게 캐시합니다. */
@Adapter(type = AdapterType.OUT)
public class MarketDataCacheAdapter implements MarketDataCachePort {
	public static final String PRICE_CACHE = "marketDataPriceCache";
	public static final String MINUTE_CANDLE_CACHE = "marketDataMinuteCandleCache";
	public static final String DAY_CANDLE_CACHE = "marketDataDayCandleCache";

	private final CacheSerializer serializer;
	private final Cache<String, byte[]> priceCache;
	private final Cache<String, byte[]> minuteCandleCache;
	private final Cache<String, byte[]> dayCandleCache;

	public MarketDataCacheAdapter(
		final CacheSerializer serializer,
		@Qualifier(PRICE_CACHE) final Cache<String, byte[]> priceCache,
		@Qualifier(MINUTE_CANDLE_CACHE) final Cache<String, byte[]> minuteCandleCache,
		@Qualifier(DAY_CANDLE_CACHE) final Cache<String, byte[]> dayCandleCache
	) {
		this.serializer = serializer;
		this.priceCache = priceCache;
		this.minuteCandleCache = minuteCandleCache;
		this.dayCandleCache = dayCandleCache;
	}

	@Override
	public Optional<MarketDataResult.Prices> findPrices(final MarketDataCommand.Prices command) {
		return find(priceCache, pricesKey(command), MarketDataResult.Prices.class);
	}

	@Override
	public MarketDataResult.Prices savePrices(
		final MarketDataCommand.Prices command,
		final MarketDataResult.Prices result
	) {
		return save(priceCache, pricesKey(command), result);
	}

	@Override
	public Optional<MarketDataResult.Candles> findCandles(final MarketDataCommand.Candles command) {
		return find(candleCache(command), candlesKey(command), MarketDataResult.Candles.class);
	}

	@Override
	public MarketDataResult.Candles saveCandles(
		final MarketDataCommand.Candles command,
		final MarketDataResult.Candles result
	) {
		return save(candleCache(command), candlesKey(command), result);
	}

	private <T> Optional<T> find(final Cache<String, byte[]> cache, final String key, final Class<T> type) {
		return Optional.ofNullable(cache.getIfPresent(key)).map(bytes -> serializer.deserialize(bytes, type));
	}

	private <T> T save(final Cache<String, byte[]> cache, final String key, final T value) {
		cache.put(key, serializer.serialize(value));
		return value;
	}

	private Cache<String, byte[]> candleCache(final MarketDataCommand.Candles command) {
		return switch (command.interval()) {
			case MINUTE -> minuteCandleCache;
			case DAY -> dayCandleCache;
		};
	}

	private String pricesKey(final MarketDataCommand.Prices command) {
		return command.symbols().stream().map(Symbol::value).sorted().collect(Collectors.joining(","));
	}

	private String candlesKey(final MarketDataCommand.Candles command) {
		return command.symbol().value() + ':' + command.interval().code() + ':' + command.count()
			+ ':' + command.before() + ':' + command.adjusted();
	}
}
