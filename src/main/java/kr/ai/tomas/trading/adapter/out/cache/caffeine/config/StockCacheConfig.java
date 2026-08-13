package kr.ai.tomas.trading.adapter.out.cache.caffeine.config;

import static kr.ai.tomas.trading.adapter.out.cache.caffeine.StockCacheAdapter.*;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

/** 종목 정보 특성에 맞는 Caffeine 캐시를 구성합니다. */
@Configuration
public class StockCacheConfig {
	private static final long STOCK_INFO_MAXIMUM_SIZE = 1_000;
	private static final long ALL_STOCKS_MAXIMUM_SIZE = 50;
	private static final Duration EXPIRE_AFTER_WRITE = Duration.ofDays(1);

	@Bean(STOCK_INFO_CACHE)
	public Cache<String, byte[]> stockInfoCache() {
		return cache(STOCK_INFO_MAXIMUM_SIZE);
	}

	@Bean(ALL_STOCKS_CACHE)
	public Cache<String, byte[]> allStocksCache() {
		return cache(ALL_STOCKS_MAXIMUM_SIZE);
	}

	private Cache<String, byte[]> cache(final long maximumSize) {
		return Caffeine.newBuilder().maximumSize(maximumSize).expireAfterWrite(EXPIRE_AFTER_WRITE).build();
	}
}
