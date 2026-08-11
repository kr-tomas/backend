package kr.ai.tomas.reporting.adapter.out.cache;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import com.github.benmanes.caffeine.cache.Caffeine;

import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;

class CaffeinePortfolioDataSnapshotAdapterTest {
	@Test
	void 포트폴리오를_저장하고_한번만_가져온다() {
		/* given */
		final CaffeinePortfolioDataSnapshotAdapter adapter =
			new CaffeinePortfolioDataSnapshotAdapter(Caffeine.newBuilder().build());
		final PortfolioDataCollectedEvent event = mock(PortfolioDataCollectedEvent.class);
		when(event.requestId()).thenReturn("request-id");

		/* when */
		adapter.save(event);

		/* then */
		assertThat(adapter.take("request-id")).contains(event);
		assertThat(adapter.take("request-id")).isEmpty();
	}
}
