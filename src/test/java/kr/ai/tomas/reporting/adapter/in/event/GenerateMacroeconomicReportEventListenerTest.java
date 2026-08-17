package kr.ai.tomas.reporting.adapter.in.event;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import kr.ai.tomas.analysis.event.MacroeconomicDataCollectedEvent;
import kr.ai.tomas.analysis.event.MacroeconomicDataCollectedEvent.FearAndGreedSnapshot;
import kr.ai.tomas.analysis.event.MacroeconomicDataCollectedEvent.ReferenceRateSnapshot;
import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.reporting.application.port.out.MarkdownDocumentPort;
import kr.ai.tomas.reporting.application.port.out.MarkdownToPdfPort;
import kr.ai.tomas.reporting.domain.MarkdownDocument;
import kr.ai.tomas.reporting.domain.MarkdownFileName;
import kr.ai.tomas.reporting.domain.SavedMarkdownDocument;
import kr.ai.tomas.reporting.domain.SavedPdfDocument;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class GenerateMacroeconomicReportEventListenerTest {
	/** 수집 이벤트로 Markdown을 저장하고 PDF를 생성하는지 검증합니다. */
	@Test
	void 거시경제_수집_이벤트로_Markdown과_PDF를_생성한다() {
		/* given */
		final MarkdownDocumentPort markdownPort = mock(MarkdownDocumentPort.class);
		final MarkdownToPdfPort pdfPort = mock(MarkdownToPdfPort.class);
		final String reportId = "20260810-macroeconomic-report";
		final String markdownName = reportId + ".md";
		when(markdownPort.save(any())).thenReturn(new SavedMarkdownDocument(markdownName, 1024L));
		when(pdfPort.convert(any())).thenReturn(new SavedPdfDocument(reportId + ".pdf", 4096L));
		final Map<String, BigDecimal> metrics = new LinkedHashMap<>();
		metrics.put("금리", new BigDecimal("3.6500"));
		final EventTrace trace = EventTrace.original(new EventId(
			"2026081003000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00")).next();
		final EventTraceContext traceContext = new EventTraceContext();
		traceContext.push(trace.next());
		final var event = new MacroeconomicDataCollectedEvent(trace, reportId, Instant.parse("2026-08-10T03:00:00Z"),
			new FearAndGreedSnapshot(new BigDecimal("67.50"), "GREED", new BigDecimal("65"),
				new BigDecimal("60"), new BigDecimal("55"), new BigDecimal("40")),
			List.of(new ReferenceRateSnapshot("SOFR", LocalDate.parse("2026-08-07"), metrics)));
		final var listener = new GenerateMacroeconomicReportEventListener(markdownPort, pdfPort, traceContext);
		log.info("Testing macroeconomic report generation event. reportId={}", reportId);

		/* when */
		final var generatedEvent = listener.generate(event);
		traceContext.pop();

		/* then */
		final ArgumentCaptor<MarkdownDocument> documentCaptor = ArgumentCaptor.forClass(MarkdownDocument.class);
		verify(markdownPort).save(documentCaptor.capture());
		assertThat(documentCaptor.getValue().content())
				.startsWith("![TOMAS](logo-tomas.png")
				.contains("# TOMAS 거시경제 리포트", "2026-08-10 12:00:00 KST", "ORG 이벤트 ID", "TRZ 이벤트 ID",
                        "| SOFR | 2026-08-07 | 금리 | 3.65 |", "GREED");
		verify(pdfPort).convert(argThat((MarkdownFileName name) -> name.value().equals(markdownName)));
		assertThat(generatedEvent.reportId()).isEqualTo(reportId);
		assertThat(generatedEvent.traceTrzEventIdValue()).endsWith("03");
		log.info("Generated report documents verified. markdownFileName={}", markdownName);
	}
}
