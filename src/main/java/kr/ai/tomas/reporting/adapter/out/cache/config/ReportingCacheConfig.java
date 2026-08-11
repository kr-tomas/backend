package kr.ai.tomas.reporting.adapter.out.cache.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;

@Configuration
public class ReportingCacheConfig {
	public static final String PORTFOLIO_SNAPSHOT_CACHE = "portfolioDataSnapshotCache";
	public static final Duration PORTFOLIO_SNAPSHOT_TTL = Duration.ofMinutes(10);
	public static final long PORTFOLIO_SNAPSHOT_MAXIMUM_SIZE = 1_000;

	@Bean(PORTFOLIO_SNAPSHOT_CACHE)
	public Cache<String, PortfolioDataCollectedEvent> portfolioDataSnapshotCache() {
		return Caffeine.newBuilder()
			.maximumSize(PORTFOLIO_SNAPSHOT_MAXIMUM_SIZE)
			.expireAfterWrite(PORTFOLIO_SNAPSHOT_TTL)
			.build();
	}
}
