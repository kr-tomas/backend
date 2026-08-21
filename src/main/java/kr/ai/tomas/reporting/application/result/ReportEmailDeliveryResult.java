package kr.ai.tomas.reporting.application.result;

import java.time.Instant;
import java.util.UUID;

import kr.ai.tomas.notification.domain.email.EmailDeliveryResult;
import kr.ai.tomas.reporting.domain.ReportId;

/**
 * 리포트 이메일 발송 완료 결과입니다.
 *
 * @param reportId 발송한 리포트 식별자
 * @param deliveryId 이메일 발송 식별자
 * @param sentAt 이메일 발송 완료 시각
 */
public record ReportEmailDeliveryResult(String reportId, UUID deliveryId, Instant sentAt) {
	/** 이메일 발송 결과와 리포트 식별자를 리포트 발송 결과로 변환합니다. */
	public static ReportEmailDeliveryResult from(
		final ReportId reportId,
		final EmailDeliveryResult deliveryResult
	) {
		return new ReportEmailDeliveryResult(
			reportId.value(), deliveryResult.deliveryId(), deliveryResult.sentAt());
	}
}
