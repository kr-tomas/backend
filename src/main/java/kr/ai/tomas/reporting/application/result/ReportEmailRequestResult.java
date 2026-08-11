package kr.ai.tomas.reporting.application.result;

import java.time.Instant;
import java.util.UUID;

/**
 * 리포트 이메일 비동기 발송 접수 결과입니다.
 *
 * @param requestId 이메일 발송 요청 식별자
 * @param reportId 발송할 리포트 식별자
 * @param status 발송 요청 상태
 * @param requestedAt 발송 요청 접수 시각
 */
public record ReportEmailRequestResult(
	UUID requestId,
	String reportId,
	ReportRequestStatus status,
	Instant requestedAt
) {
}
