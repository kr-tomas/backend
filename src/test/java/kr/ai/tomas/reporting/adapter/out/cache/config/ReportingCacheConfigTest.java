package kr.ai.tomas.reporting.adapter.out.cache.config;

import static kr.ai.tomas.reporting.adapter.out.cache.config.ReportingCacheConfig.*;
import static org.assertj.core.api.Assertions.*;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

class ReportingCacheConfigTest {
	@Test
	void 포트폴리오_스냅샷_캐시는_크기와_TTL을_제한한다() {
		final var cache = new ReportingCacheConfig().portfolioDataSnapshotCache();

		assertThat(cache.policy().eviction()).get()
			.extracting(policy -> policy.getMaximum())
			.isEqualTo(PORTFOLIO_SNAPSHOT_MAXIMUM_SIZE);
		assertThat(cache.policy().expireAfterWrite()).get()
			.extracting(policy -> policy.getExpiresAfter(TimeUnit.MILLISECONDS))
			.isEqualTo(PORTFOLIO_SNAPSHOT_TTL.toMillis());
	}
}
