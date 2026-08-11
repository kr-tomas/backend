package kr.ai.tomas.reporting.application.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import kr.ai.tomas.analysis.event.MacroeconomicDataRequestedEvent;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.event.ReliableEventPublisher;
import kr.ai.tomas.reporting.application.port.in.CreateMacroeconomicReportUseCase;
import kr.ai.tomas.reporting.application.port.out.MarkdownToPdfPort;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import kr.ai.tomas.reporting.domain.MarkdownFileName;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class CreateMacroeconomicReportService implements CreateMacroeconomicReportUseCase {
	private static final DateTimeFormatter REPORT_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

	private final ReliableEventPublisher eventPublisher;
	private final MarkdownToPdfPort markdownToPdfPort;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;

	/**
	 * 거시경제 데이터 조회 이벤트를 발행하고 PDF 생성 완료 결과를 반환합니다.
	 *
	 * @return 생성된 거시경제 리포트 정보
	 */
	@Override
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.ORIGINAL)
	public MacroeconomicReportRequestResult createMacroeconomicReport() {
		final String reportId = REPORT_DATE_FORMAT.format(LocalDate.now(clock)) + "-macroeconomic-report";
		final EventTrace trace = eventTraceContext.current();
		final Instant requestedAt = Instant.now(clock);
		final ReportRequestContext request = new ReportRequestContext(trace, reportId, requestedAt);
		final var completedReport = markdownToPdfPort.find(new MarkdownFileName(reportId + ".md"));
		if (completedReport.isPresent()) {
			return requestResult(request, ReportRequestStatus.COMPLETED);
		}
		final MacroeconomicDataRequestedEvent event = new MacroeconomicDataRequestedEvent(trace, reportId, requestedAt);
		eventPublisher.publishAsyncUnlimited(event);
		return requestResult(request, ReportRequestStatus.ACCEPTED);
	}

	/** 이벤트 추적 정보와 접수 상태를 비동기 생성 요청 결과로 변환합니다. */
	private MacroeconomicReportRequestResult requestResult(
		final ReportRequestContext request,
		final ReportRequestStatus status
	) {
		return MacroeconomicReportRequestResult.builder()
			.orgEventId(request.trace().orgEventIdValue())
			.trzEventId(request.trace().trzEventIdValue())
			.reportId(request.reportId())
			.status(status)
			.requestedAt(request.requestedAt())
			.build();
	}

	/** 거시경제 리포트 요청 처리 중 공유되는 추적 정보와 식별자를 묶습니다. */
	private record ReportRequestContext(EventTrace trace, String reportId, Instant requestedAt) {
	}
}
