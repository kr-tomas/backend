package kr.ai.tomas.reporting.application.result;

import java.time.Instant;

import lombok.Builder;

@Builder
public record MacroeconomicReportRequestResult(
	String orgEventId,
	String trzEventId,
	String reportId,
	ReportRequestStatus status,
	Instant requestedAt
) {
}
