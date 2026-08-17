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
import kr.ai.tomas.reporting.application.result.MacroeconomicReportRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import kr.ai.tomas.reporting.application.port.out.MarkdownToPdfPort;
import kr.ai.tomas.reporting.domain.SavedPdfDocument;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class CreateMacroeconomicReportServiceTest {
	/** 이벤트를 비동기로 발행하고 완료를 기다리지 않은 접수 결과를 반환하는지 검증합니다. */
	@Test
	void 이벤트를_비동기로_발행하고_접수_결과를_반환한다() {
		/* given */
		final ReliableEventPublisher publisher = mock(ReliableEventPublisher.class);
		final MarkdownToPdfPort pdfPort = mock(MarkdownToPdfPort.class);
		final EventTraceContext traceContext = new EventTraceContext();
		final Instant now = Instant.parse("2026-08-10T03:00:00Z");
		traceContext.push(trace());
		final var service = new CreateMacroeconomicReportService(
			publisher, pdfPort, traceContext, Clock.fixed(now, ZoneOffset.UTC));
		log.info("Testing macroeconomic report use case success.");

		/* when */
		final MacroeconomicReportRequestResult result = service.createMacroeconomicReport();
		traceContext.pop();

		/* then */
		assertThat(result.reportId()).isEqualTo("20260810-macroeconomic-report");
		assertThat(result.orgEventId()).endsWith("00");
		assertThat(result.trzEventId()).endsWith("01");
		assertThat(result.status()).isEqualTo(ReportRequestStatus.ACCEPTED);
		assertThat(result.requestedAt()).isEqualTo(now);
		verify(pdfPort).find(argThat(fileName -> fileName.value().equals(result.reportId() + ".md")));
		verify(publisher).publishAsyncUnlimited(any());
	}

	/** 같은 일자의 리포트가 이미 완료되었으면 이벤트를 다시 발행하지 않는지 검증합니다. */
	@Test
	void 동일한_일자의_리포트가_있으면_기존_결과를_반환한다() {
		/* given */
		final ReliableEventPublisher publisher = mock(ReliableEventPublisher.class);
		final MarkdownToPdfPort pdfPort = mock(MarkdownToPdfPort.class);
		final EventTraceContext traceContext = new EventTraceContext();
		final Instant now = Instant.parse("2026-08-10T03:00:00Z");
		when(pdfPort.find(any())).thenReturn(java.util.Optional.of(
			new SavedPdfDocument("20260810-macroeconomic-report.pdf", 8192L)));
		traceContext.push(trace());
		final var service = new CreateMacroeconomicReportService(
			publisher, pdfPort, traceContext, Clock.fixed(now, ZoneOffset.UTC));
		log.info("Testing existing daily macroeconomic report.");

		/* when */
		final MacroeconomicReportRequestResult result = service.createMacroeconomicReport();

		/* then */
		traceContext.pop();
		assertThat(result.reportId()).isEqualTo("20260810-macroeconomic-report");
		assertThat(result.status()).isEqualTo(ReportRequestStatus.COMPLETED);
		assertThat(result.requestedAt()).isEqualTo(now);
		verifyNoInteractions(publisher);
	}

	/** 테스트용 원본 이벤트 추적 정보를 생성합니다. */
	private static EventTrace trace() {
		return EventTrace.original(new EventId(
			"2026081003000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00"));
	}
}
