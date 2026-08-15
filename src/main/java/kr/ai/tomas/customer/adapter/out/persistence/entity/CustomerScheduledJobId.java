package kr.ai.tomas.customer.adapter.out.persistence.entity;

import java.io.Serializable;

import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerScheduledJobId implements Serializable {
	private String customerId;
	private ScheduledJobType jobType;
}
