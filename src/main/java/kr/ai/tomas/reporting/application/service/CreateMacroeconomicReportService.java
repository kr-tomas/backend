package kr.ai.tomas.reporting.application.service;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.context.ApplicationEventPublisher;

import kr.ai.tomas.analysis.event.MacroeconomicDataRequestedEvent;
import kr.ai.tomas.common.annotation.EventTracePropagation;
import kr.ai.tomas.common.annotation.EventTracked;
import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.reporting.application.port.in.CreateMacroeconomicReportUseCase;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportResult;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class CreateMacroeconomicReportService implements CreateMacroeconomicReportUseCase {
	private static final DateTimeFormatter REPORT_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

	private final ApplicationEventPublisher eventPublisher;
	private final MacroeconomicReportCompletionRegistry completionRegistry;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;

	/**
	 * 거시경제 데이터 조회 이벤트를 발행하고 PDF 생성 완료 결과를 반환합니다.
	 *
	 * @return 생성된 거시경제 리포트 정보
	 */
	@Override
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.ORIGINAL)
	public synchronized MacroeconomicReportResult createMacroeconomicReport() {
		final String reportId = REPORT_DATE_FORMAT.format(LocalDate.now(clock)) + "-macroeconomic-report";
		final var completedReport = completionRegistry.find(reportId);
		if (completedReport.isPresent()) {
			log.info("Returning existing macroeconomic report. reportId={}, pdfFileName={}",
				reportId, completedReport.get().pdfFileName());
			return completedReport.get();
		}
		final EventTrace trace = eventTraceContext.current();
		final MacroeconomicDataRequestedEvent event =
			new MacroeconomicDataRequestedEvent(trace, reportId, Instant.now(clock));
		log.info("Publishing macroeconomic report request. orgEventId={}, trzEventId={}, reportId={}",
			trace.orgEventId(), trace.trzEventId(), reportId);
		eventPublisher.publishEvent(event);
		final MacroeconomicReportResult result = completionRegistry.find(reportId)
			.orElseThrow(() -> new ReportingException(MACROECONOMIC_REPORT_NOT_COMPLETED));
		log.info(
			"Macroeconomic report completed. orgEventId={}, trzEventId={}, reportId={}, pdfFileName={}, pdfSizeInBytes={}",
			result.orgEventId(), result.trzEventId(), result.reportId(), result.pdfFileName(), result.pdfSizeInBytes());
		return result;
	}
}
