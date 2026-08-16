package kr.ai.tomas.email.application.command;

import java.time.Instant;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.email.domain.EmailDeliveryStatus;
import kr.ai.tomas.email.domain.MaskedEmailAddress;
import lombok.Builder;

/** 이메일 발송 최종 결과를 저장하기 위한 명령입니다. */
@Builder
public record RecordEmailDeliveryCommand(
	ObjectId originalEventId,
	String transactionDate,
	String transactionTime,
	MaskedEmailAddress recipient,
	EmailDeliveryStatus status,
	String errorCode,
	Instant completedAt
) {
}
