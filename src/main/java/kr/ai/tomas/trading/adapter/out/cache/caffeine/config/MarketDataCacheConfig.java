package kr.ai.tomas.trading.adapter.out.cache.caffeine.config;

import static kr.ai.tomas.trading.adapter.out.cache.caffeine.MarketDataCacheAdapter.*;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

/** 시세 데이터 특성에 맞는 Caffeine 캐시를 구성합니다. */
@Configuration
public class MarketDataCacheConfig {
	private static final long MAXIMUM_SIZE = 1_000;

	@Bean(PRICE_CACHE)
	public Cache<String, byte[]> priceCache() {
		return cache(Duration.ofSeconds(1));
	}

	@Bean(MINUTE_CANDLE_CACHE)
	public Cache<String, byte[]> minuteCandleCache() {
		return cache(Duration.ofMinutes(1));
	}

	@Bean(DAY_CANDLE_CACHE)
	public Cache<String, byte[]> dayCandleCache() {
		return cache(Duration.ofDays(1));
	}

	private Cache<String, byte[]> cache(final Duration ttl) {
		return Caffeine.newBuilder().maximumSize(MAXIMUM_SIZE).expireAfterWrite(ttl).build();
	}
}
