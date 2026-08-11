package kr.ai.tomas.reporting.adapter.in.api;

import java.time.Instant;

import kr.ai.tomas.reporting.application.result.PortfolioReportResult;
import lombok.Builder;

@Builder
public record PortfolioReportResponse(
	String orgEventId,
	String trzEventId,
	String reportId,
	String markdownFileName,
	String pdfFileName,
	long pdfSizeInBytes,
	Instant createdAt
) {
	/** 애플리케이션 결과를 API 응답으로 변환합니다. */
	public static PortfolioReportResponse from(final PortfolioReportResult result) {
		return PortfolioReportResponse.builder()
			.orgEventId(result.orgEventId())
			.trzEventId(result.trzEventId())
			.reportId(result.reportId())
			.markdownFileName(result.markdownFileName())
			.pdfFileName(result.pdfFileName())
			.pdfSizeInBytes(result.pdfSizeInBytes())
			.createdAt(result.createdAt())
			.build();
	}
}
