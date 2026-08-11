package kr.ai.tomas.reporting.adapter.out.cache;

import static kr.ai.tomas.reporting.adapter.out.cache.config.ReportingCacheConfig.*;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Qualifier;

import com.github.benmanes.caffeine.cache.Cache;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.reporting.application.port.out.PortfolioDataSnapshotPort;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;

@Adapter(type = AdapterType.OUT)
public class CaffeinePortfolioDataSnapshotAdapter implements PortfolioDataSnapshotPort {
	private final Cache<String, PortfolioDataCollectedEvent> cache;

	public CaffeinePortfolioDataSnapshotAdapter(
		@Qualifier(PORTFOLIO_SNAPSHOT_CACHE) final Cache<String, PortfolioDataCollectedEvent> cache
	) {
		this.cache = cache;
	}

	@Override
	public void save(final PortfolioDataCollectedEvent event) {
		cache.put(event.requestId(), event);
	}

	@Override
	public Optional<PortfolioDataCollectedEvent> take(final String requestId) {
		return Optional.ofNullable(cache.asMap().remove(requestId));
	}
}
