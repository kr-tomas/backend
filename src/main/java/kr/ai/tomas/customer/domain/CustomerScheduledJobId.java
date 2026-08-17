package kr.ai.tomas.customer.domain;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;

/** 고객의 정기 작업 등록 복합 식별자입니다. */
@Embeddable
public record CustomerScheduledJobId(
	@Column(name = "customer_id", nullable = false, columnDefinition = "CHAR(36)")
	String customerId,
	@Enumerated(EnumType.STRING)
	@Column(name = "job_type", nullable = false, length = 50)
	ScheduledJobType jobType
) implements Serializable {
}
