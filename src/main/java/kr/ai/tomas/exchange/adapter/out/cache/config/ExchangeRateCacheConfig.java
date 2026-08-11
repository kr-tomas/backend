package kr.ai.tomas.exchange.adapter.out.cache.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import kr.ai.tomas.exchange.adapter.out.cache.ExchangeRateCacheKey;
import kr.ai.tomas.exchange.domain.ExchangeRate;

@Configuration
public class ExchangeRateCacheConfig {
	public static final String CACHE_BEAN_NAME = "exchangeRateCache";
	public static final Duration TTL = Duration.ofMinutes(1);
	public static final long MAXIMUM_SIZE = 1_000;

	@Bean(CACHE_BEAN_NAME)
	public Cache<ExchangeRateCacheKey, ExchangeRate> exchangeRateCache() {
		return Caffeine.newBuilder()
			.maximumSize(MAXIMUM_SIZE)
			.expireAfterWrite(TTL)
			.build();
	}
}
