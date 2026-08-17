package kr.ai.tomas.reporting.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.ReliableEventPublisher;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.reporting.application.result.PortfolioReportRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import kr.ai.tomas.trading.event.BrokerSnapshot;
import kr.ai.tomas.trading.event.PortfolioDataRequestedEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class CreatePortfolioReportServiceTest {
	/** 이벤트를 비동기로 발행하고 포트폴리오 생성 접수 결과를 즉시 반환하는지 검증합니다. */
	@Test
	void 이벤트를_비동기로_발행하고_접수_결과를_반환한다() {
		/* given */
		final ReliableEventPublisher publisher = mock(ReliableEventPublisher.class);
		final EventTraceContext traceContext = new EventTraceContext();
		final Instant now = Instant.parse("2026-08-10T03:00:00Z");
		traceContext.push(trace());
		final var service = new CreatePortfolioReportService(
			publisher, traceContext, Clock.fixed(now, ZoneOffset.UTC));
		log.info("Testing portfolio report use case success.");

		/* when */
		final PortfolioReportRequestResult result = service.createPortfolioReport("TOSS", 2);
		traceContext.pop();

		/* then */
		assertThat(result.requestId()).isEqualTo(result.orgEventId());
		assertThat(result.brokerCode()).isEqualTo("TOSS");
		assertThat(result.accountSequence()).isEqualTo(2);
		assertThat(result.status()).isEqualTo(ReportRequestStatus.ACCEPTED);
		assertThat(result.requestedAt()).isEqualTo(now);
		verify(publisher).publishAsync(argThat((Object event) -> event instanceof PortfolioDataRequestedEvent request
			&& request.broker().equals(new BrokerSnapshot("TOSS")) && request.accountSequence() == 2));
	}

	private static EventTrace trace() {
		return EventTrace.original(new EventId("2026081003000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00"));
	}
}
