package kr.ai.tomas.trading.adapter.out.cache.caffeine;

import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Qualifier;

import com.github.benmanes.caffeine.cache.Cache;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.infrastructure.CacheSerializer;
import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.application.port.out.StockCachePort;
import kr.ai.tomas.trading.application.result.StockResult;
import kr.ai.tomas.trading.domain.Symbol;

/** 종목 기본 정보와 전체 종목 조회 결과를 하루 동안 캐시합니다. */
@Adapter(type = AdapterType.OUT)
public class StockCacheAdapter implements StockCachePort {
	public static final String STOCK_INFO_CACHE = "stockInfoCache";
	public static final String ALL_STOCKS_CACHE = "allStocksCache";

	private final CacheSerializer serializer;
	private final Cache<String, byte[]> stockInfoCache;
	private final Cache<String, byte[]> allStocksCache;

	public StockCacheAdapter(
		final CacheSerializer serializer,
		@Qualifier(STOCK_INFO_CACHE) final Cache<String, byte[]> stockInfoCache,
		@Qualifier(ALL_STOCKS_CACHE) final Cache<String, byte[]> allStocksCache
	) {
		this.serializer = serializer;
		this.stockInfoCache = stockInfoCache;
		this.allStocksCache = allStocksCache;
	}

	@Override
	public Optional<StockResult.Stocks> findStocks(final StockCommand.Stocks command) {
		return find(stockInfoCache, stocksKey(command), StockResult.Stocks.class);
	}

	@Override
	public StockResult.Stocks saveStocks(final StockCommand.Stocks command, final StockResult.Stocks result) {
		return save(stockInfoCache, stocksKey(command), result);
	}

	@Override
	public Optional<StockResult.AllStocks> findAllStocks(final StockCommand.AllStocks command) {
		return find(allStocksCache, allStocksKey(command), StockResult.AllStocks.class);
	}

	@Override
	public StockResult.AllStocks saveAllStocks(
		final StockCommand.AllStocks command,
		final StockResult.AllStocks result
	) {
		return save(allStocksCache, allStocksKey(command), result);
	}

	private <T> Optional<T> find(final Cache<String, byte[]> cache, final String key, final Class<T> type) {
		return Optional.ofNullable(cache.getIfPresent(key)).map(bytes -> serializer.deserialize(bytes, type));
	}

	private <T> T save(final Cache<String, byte[]> cache, final String key, final T value) {
		cache.put(key, serializer.serialize(value));
		return value;
	}

	private String stocksKey(final StockCommand.Stocks command) {
		return command.symbols().stream().map(Symbol::value).sorted().collect(Collectors.joining(","));
	}

	private String allStocksKey(final StockCommand.AllStocks command) {
		return command.market() + ":" + command.status() + ":" + command.securityType() + ":" + command.commonShare();
	}
}
