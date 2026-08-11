package kr.ai.tomas.reporting.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;

class PortfolioDataSnapshotRegistryTest {
	@Test
	void 포트폴리오를_저장하고_한번만_가져온다() {
		/* given */
		final PortfolioDataSnapshotRegistry registry = new PortfolioDataSnapshotRegistry();
		final PortfolioDataCollectedEvent event = mock(PortfolioDataCollectedEvent.class);
		when(event.requestId()).thenReturn("request-id");

		/* when */
		registry.save(event);

		/* then */
		assertThat(registry.take("request-id")).contains(event);
		assertThat(registry.take("request-id")).isEmpty();
	}
}
