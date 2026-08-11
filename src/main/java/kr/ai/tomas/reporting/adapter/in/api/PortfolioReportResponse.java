package kr.ai.tomas.reporting.adapter.in.api;

import java.time.Instant;

import kr.ai.tomas.reporting.application.result.PortfolioReportRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import lombok.Builder;

@Builder
public record PortfolioReportResponse(
	String orgEventId,
	String trzEventId,
	String requestId,
	String brokerCode,
	int accountSequence,
	ReportRequestStatus status,
	Instant requestedAt
) {
	/** 애플리케이션 결과를 API 응답으로 변환합니다. */
	public static PortfolioReportResponse from(final PortfolioReportRequestResult result) {
		return PortfolioReportResponse.builder()
			.orgEventId(result.orgEventId())
			.trzEventId(result.trzEventId())
			.requestId(result.requestId())
			.brokerCode(result.brokerCode())
			.accountSequence(result.accountSequence())
			.status(result.status())
			.requestedAt(result.requestedAt())
			.build();
	}
}
