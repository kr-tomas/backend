package kr.ai.tomas.email.domain;

import java.time.Instant;
import java.util.UUID;

import lombok.Builder;

/**
 * 이메일 공급자의 전송 완료 결과입니다.
 *
 * @param deliveryId 이메일 발송 식별자
 * @param sentAt 이메일 전송 완료 시각
 */
@Builder
public record EmailDeliveryResult(UUID deliveryId, Instant sentAt) {
}
