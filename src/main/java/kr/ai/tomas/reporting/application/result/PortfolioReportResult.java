package kr.ai.tomas.reporting.application.result;

import java.time.Instant;

import lombok.Builder;

@Builder
public record PortfolioReportResult(
	String orgEventId,
	String trzEventId,
	String reportId,
	String markdownFileName,
	String pdfFileName,
	long pdfSizeInBytes,
	Instant createdAt
) {
}
