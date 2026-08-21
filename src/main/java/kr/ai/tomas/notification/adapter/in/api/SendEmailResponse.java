package kr.ai.tomas.notification.adapter.in.api;

import java.time.Instant;
import java.util.UUID;

import kr.ai.tomas.notification.domain.email.EmailDeliveryResult;

/**
 * 이메일 발송 완료 응답입니다.
 *
 * @param deliveryId 이메일 발송 식별자
 * @param sentAt 이메일 전송 완료 시각
 */
public record SendEmailResponse(UUID deliveryId, Instant sentAt) {
	/**
	 * 이메일 발송 결과를 API 응답으로 변환합니다.
	 *
	 * @param result 이메일 발송 결과
	 * @return 이메일 발송 완료 응답
	 */
	public static SendEmailResponse from(final EmailDeliveryResult result) {
		return new SendEmailResponse(result.deliveryId(), result.sentAt());
	}
}
