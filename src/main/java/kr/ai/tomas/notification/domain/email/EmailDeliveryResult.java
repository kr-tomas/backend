package kr.ai.tomas.notification.domain.email;

import static kr.ai.tomas.notification.domain.email.exception.EmailErrorCode.*;

import java.time.Instant;
import java.util.UUID;

import kr.ai.tomas.notification.domain.email.exception.EmailException;
import lombok.Builder;

/**
 * 이메일 공급자의 전송 완료 결과입니다.
 *
 * @param deliveryId 이메일 발송 식별자
 * @param sentAt 이메일 전송 완료 시각
 */
@Builder
public record EmailDeliveryResult(UUID deliveryId, Instant sentAt) {
	/**
	 * 발송 식별자와 완료 시각이 모두 존재하는지 검증합니다.
	 *
	 * @param deliveryId 이메일 발송 식별자
	 * @param sentAt 이메일 전송 완료 시각
	 * @throws EmailException 발송 결과의 필수값이 없는 경우
	 */
	public EmailDeliveryResult {
		if (deliveryId == null || sentAt == null) {
			throw new EmailException(EMAIL_DELIVERY_RESULT_INVALID);
		}
	}
}
