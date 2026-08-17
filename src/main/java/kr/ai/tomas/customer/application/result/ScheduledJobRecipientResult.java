package kr.ai.tomas.customer.application.result;

import kr.ai.tomas.common.persistence.ObjectId;
import lombok.Builder;

/** 정기 작업 결과를 받을 고객 정보입니다. */
@Builder
public record ScheduledJobRecipientResult(ObjectId customerId, String emailAddress) {
}
