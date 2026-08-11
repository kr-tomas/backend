package kr.ai.tomas.reporting.adapter.in.api;

import java.time.Instant;
import java.util.UUID;

import kr.ai.tomas.reporting.application.result.ReportEmailRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;

/**
 * 리포트 이메일 비동기 발송 접수 HTTP 응답입니다.
 *
 * @param requestId 이메일 발송 요청 식별자
 * @param reportId 발송할 리포트 식별자
 * @param status 발송 요청 상태
 * @param requestedAt 발송 요청 접수 시각
 */
public record SendReportEmailResponse(
	UUID requestId,
	String reportId,
	ReportRequestStatus status,
	Instant requestedAt
) {
	/** 이메일 발송 접수 결과를 HTTP 응답으로 변환합니다. */
	public static SendReportEmailResponse from(final ReportEmailRequestResult result) {
		return new SendReportEmailResponse(
			result.requestId(), result.reportId(), result.status(), result.requestedAt());
	}
}
