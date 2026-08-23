package kr.ai.tomas.customer.application.result;

import java.util.List;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.Builder;

/** 고객의 등록 정보, 증권사 등록 현황, 정기 작업 구독 현황입니다. */
@Builder
public record CustomerResult(
	ObjectId customerId,
	String nickname,
	String emailAddress,
	List<Broker> brokers,
	List<ScheduledJob> scheduledJobs
) {
	/** 고객이 등록한 증권사입니다. */
	@Builder
	public record Broker(String brokerCode) {
	}

	/** 고객의 정기 작업 구독 여부입니다. */
	@Builder
	public record ScheduledJob(ScheduledJobType jobType, boolean enabled) {
	}
}
