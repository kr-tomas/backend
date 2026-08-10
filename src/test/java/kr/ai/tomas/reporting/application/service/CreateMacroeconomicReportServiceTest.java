package kr.ai.tomas.reporting.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import kr.ai.tomas.analysis.event.MacroeconomicDataRequestedEvent;
import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportResult;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class CreateMacroeconomicReportServiceTest {
	/** 이벤트 처리 완료 결과를 API용 결과로 반환하는지 검증합니다. */
	@Test
	void 이벤트를_발행하고_완료된_리포트를_반환한다() {
		/* given */
		final ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
		final MacroeconomicReportCompletionRegistry registry = new MacroeconomicReportCompletionRegistry();
		final EventTraceContext traceContext = new EventTraceContext();
		final Instant now = Instant.parse("2026-08-10T03:00:00Z");
		traceContext.push(trace());
		doAnswer(invocation -> {
			final MacroeconomicDataRequestedEvent event = invocation.getArgument(0);
			registry.complete(new MacroeconomicReportResult(event.trace().orgEventId().value(),
				event.trace().trzEventId().value(), event.reportId(), "macro.md", "macro.pdf", 8192L, now));
			return null;
		}).when(publisher).publishEvent(any(Object.class));
		final var service = new CreateMacroeconomicReportService(
			publisher, registry, traceContext, Clock.fixed(now, ZoneOffset.UTC));
		log.info("Testing macroeconomic report use case success.");

		/* when */
		final MacroeconomicReportResult result = service.createMacroeconomicReport();
		traceContext.pop();

		/* then */
		assertThat(result.pdfFileName()).isEqualTo("macro.pdf");
		assertThat(result.reportId()).isEqualTo("20260810-macroeconomic-report");
		assertThat(result.orgEventId()).endsWith("00");
		assertThat(result.trzEventId()).endsWith("00");
		assertThat(result.pdfSizeInBytes()).isEqualTo(8192L);
		assertThat(registry.find(result.reportId())).contains(result);
		verify(publisher).publishEvent(isA(MacroeconomicDataRequestedEvent.class));
	}

	/** 같은 일자의 리포트가 이미 완료되었으면 이벤트를 다시 발행하지 않는지 검증합니다. */
	@Test
	void 동일한_일자의_리포트가_있으면_기존_결과를_반환한다() {
		/* given */
		final ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
		final MacroeconomicReportCompletionRegistry registry = new MacroeconomicReportCompletionRegistry();
		final EventTraceContext traceContext = new EventTraceContext();
		final Instant now = Instant.parse("2026-08-10T03:00:00Z");
		final MacroeconomicReportResult existing = new MacroeconomicReportResult(
			"org-event-id", "trz-event-id", "20260810-macroeconomic-report",
			"20260810-macroeconomic-report.md", "20260810-macroeconomic-report.pdf", 8192L, now);
		registry.complete(existing);
		final var service = new CreateMacroeconomicReportService(
			publisher, registry, traceContext, Clock.fixed(now, ZoneOffset.UTC));
		log.info("Testing existing daily macroeconomic report. reportId={}", existing.reportId());

		/* when */
		final MacroeconomicReportResult result = service.createMacroeconomicReport();

		/* then */
		assertThat(result).isSameAs(existing);
		verifyNoInteractions(publisher);
	}

	/** 이벤트가 완료 결과를 만들지 않으면 ReportingException을 반환하는지 검증합니다. */
	@Test
	void 이벤트_처리가_완료되지_않으면_ReportingException을_발생시킨다() {
		/* given */
		final ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
		final EventTraceContext traceContext = new EventTraceContext();
		traceContext.push(trace());
		final var service = new CreateMacroeconomicReportService(publisher,
			new MacroeconomicReportCompletionRegistry(), traceContext, Clock.systemUTC());
		log.info("Testing incomplete macroeconomic report event.");

		/* when & then */
		assertThatThrownBy(service::createMacroeconomicReport)
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00011");
		traceContext.pop();
	}

	/** 테스트용 원본 이벤트 추적 정보를 생성합니다. */
	private static EventTrace trace() {
		return EventTrace.original(new EventId(
			"2026081003000000REPT" + "a".repeat(32) + "00"));
	}
}
