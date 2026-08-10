package kr.ai.tomas.reporting.adapter.in.api;

import java.time.Instant;
import java.util.UUID;

import kr.ai.tomas.reporting.application.result.MacroeconomicReportResult;
import lombok.Builder;

@Builder
public record MacroeconomicReportResponse(
	String orgEventId,
	String trzEventId,
	String reportId,
	String markdownFileName,
	String pdfFileName,
	long pdfSizeInBytes,
	Instant createdAt
) {
	/** 애플리케이션 결과를 API 응답으로 변환합니다. */
	public static MacroeconomicReportResponse from(final MacroeconomicReportResult result) {
		return MacroeconomicReportResponse.builder()
			.orgEventId(result.orgEventId())
			.trzEventId(result.trzEventId())
			.reportId(result.reportId())
			.createdAt(result.createdAt())
			.markdownFileName(result.markdownFileName())
			.pdfFileName(result.pdfFileName())
			.pdfSizeInBytes(result.pdfSizeInBytes())
			.build();
	}
}
