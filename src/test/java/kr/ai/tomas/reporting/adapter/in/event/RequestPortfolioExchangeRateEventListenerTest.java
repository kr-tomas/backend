package kr.ai.tomas.reporting.adapter.in.event;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.exchange.event.ExchangeRateRequestedEvent;
import kr.ai.tomas.reporting.application.port.out.PortfolioDataSnapshotPort;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;

class RequestPortfolioExchangeRateEventListenerTest {
	@Test
	void 포트폴리오를_보관하고_USD_KRW_환율을_요청한다() {
		/* given */
		final Instant now = Instant.parse("2026-08-10T03:00:00Z");
		final EventTrace trace = EventTrace.original(
			new EventId("2026081003000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00"));
		final PortfolioDataCollectedEvent portfolio = mock(PortfolioDataCollectedEvent.class);
		when(portfolio.trace()).thenReturn(trace);
		when(portfolio.requestId()).thenReturn("request-id");
		when(portfolio.reportId()).thenReturn("portfolio-report");
		final PortfolioDataSnapshotPort snapshotPort = mock(PortfolioDataSnapshotPort.class);
		final EventTraceContext context = new EventTraceContext();
		context.push(trace.next());
		final RequestPortfolioExchangeRateEventListener listener = new RequestPortfolioExchangeRateEventListener(
			snapshotPort, context, Clock.fixed(now, ZoneOffset.UTC));

		/* when */
		final ExchangeRateRequestedEvent request = listener.request(portfolio);
		context.pop();

		/* then */
		assertThat(request.requestId()).isEqualTo("request-id");
		assertThat(request.baseCurrency()).isEqualTo(Currency.USD);
		assertThat(request.quoteCurrency()).isEqualTo(Currency.KRW);
		assertThat(request.amount()).isOne();
		assertThat(request.requestedAt()).isEqualTo(now);
		verify(snapshotPort).save(portfolio);
	}
}
