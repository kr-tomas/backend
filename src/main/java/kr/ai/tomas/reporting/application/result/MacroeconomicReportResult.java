package kr.ai.tomas.reporting.application.result;

import java.time.Instant;
import java.util.UUID;

import lombok.Builder;

@Builder
public record MacroeconomicReportResult(
	String orgEventId,
	String trzEventId,
	String reportId,
	String markdownFileName,
	String pdfFileName,
	long pdfSizeInBytes,
	Instant createdAt
) {
}
