package kr.ai.tomas.reporting.adapter.in.api;

import java.time.Instant;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import lombok.Builder;

@Builder
public record MacroeconomicReportResponse(
	String orgEventId,
	String trzEventId,
	String reportId,
	ReportRequestStatus status,
	Instant requestedAt
) {
	/** 애플리케이션 결과를 API 응답으로 변환합니다. */
	public static MacroeconomicReportResponse from(final MacroeconomicReportRequestResult result) {
		return MacroeconomicReportResponse.builder()
			.orgEventId(result.orgEventId())
			.trzEventId(result.trzEventId())
			.reportId(result.reportId())
			.status(result.status())
			.requestedAt(result.requestedAt())
			.build();
	}
}
