package kr.ai.tomas.reporting.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.reporting.application.result.PortfolioReportResult;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import kr.ai.tomas.trading.event.BrokerSnapshot;
import kr.ai.tomas.trading.event.PortfolioDataRequestedEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class CreatePortfolioReportServiceTest {
	/** 이벤트 처리 완료 결과를 포트폴리오 API 결과로 반환하는지 검증합니다. */
	@Test
	void 이벤트를_발행하고_완료된_포트폴리오_리포트를_반환한다() {
		/* given */
		final ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
		final PortfolioReportCompletionRegistry registry = new PortfolioReportCompletionRegistry();
		final EventTraceContext traceContext = new EventTraceContext();
		final Instant now = Instant.parse("2026-08-10T03:00:00Z");
		traceContext.push(trace());
		doAnswer(invocation -> {
			final PortfolioDataRequestedEvent event = invocation.getArgument(0);
			registry.complete(event.requestId(), PortfolioReportResult.builder()
				.orgEventId(event.trace().orgEventId().value())
				.trzEventId(event.trace().trzEventId().value())
				.reportId("20260810-120000-TOSS-1234567890")
				.markdownFileName("portfolio.md")
				.pdfFileName("portfolio.pdf")
				.pdfSizeInBytes(4096L)
				.createdAt(now)
				.build());
			return null;
		}).when(publisher).publishEvent(any(Object.class));
		final var service = new CreatePortfolioReportService(
			publisher, registry, traceContext, Clock.fixed(now, ZoneOffset.UTC));
		log.info("Testing portfolio report use case success.");

		/* when */
		final PortfolioReportResult result = service.createPortfolioReport("TOSS", 2);
		traceContext.pop();

		/* then */
		assertThat(result.reportId()).isEqualTo("20260810-120000-TOSS-1234567890");
		assertThat(result.pdfFileName()).isEqualTo("portfolio.pdf");
		verify(publisher).publishEvent(argThat((Object event) -> event instanceof PortfolioDataRequestedEvent request
			&& request.broker().equals(new BrokerSnapshot("TOSS")) && request.accountSequence() == 2));
	}

	/** 이벤트가 완료되지 않으면 Reporting 오류를 반환하는지 검증합니다. */
	@Test
	void 이벤트가_완료되지_않으면_ReportingException이_발생한다() {
		/* given */
		final EventTraceContext traceContext = new EventTraceContext();
		traceContext.push(trace());
		final var service = new CreatePortfolioReportService(mock(ApplicationEventPublisher.class),
			new PortfolioReportCompletionRegistry(), traceContext, Clock.systemUTC());

		/* when & then */
		assertThatThrownBy(() -> service.createPortfolioReport("TOSS", 1))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00012");
		traceContext.pop();
	}

	private static EventTrace trace() {
		return EventTrace.original(new EventId("2026081003000000REPT" + "a".repeat(32) + "00"));
	}
}
