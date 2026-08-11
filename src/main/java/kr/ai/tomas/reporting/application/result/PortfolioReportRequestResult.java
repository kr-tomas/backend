package kr.ai.tomas.reporting.application.result;

import java.time.Instant;

import lombok.Builder;

@Builder
public record PortfolioReportRequestResult(
	String orgEventId,
	String trzEventId,
	String requestId,
	String brokerCode,
	int accountSequence,
	ReportRequestStatus status,
	Instant requestedAt
) {
}
