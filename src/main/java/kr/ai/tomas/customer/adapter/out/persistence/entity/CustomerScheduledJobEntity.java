package kr.ai.tomas.customer.adapter.out.persistence.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.CompactUuid;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 고객별 정기 작업 사용 여부 Entity입니다. */
@Getter
@Entity
@Table(name = "customer_scheduled_job", schema = "CUST")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerScheduledJobEntity extends AuditableEntity {
	@Id
	@Column(name = "customer_scheduled_job_id", columnDefinition = "CHAR(32)")
	private String customerScheduledJobId;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false, columnDefinition = "CHAR(32)")
	private CustomerEntity customer;
	@Enumerated(EnumType.STRING)
	@Column(name = "job_type", nullable = false, length = 50)
	private ScheduledJobType jobType;
	@Column(name = "enabled", nullable = false)
	private boolean enabled;

	@Builder
	private CustomerScheduledJobEntity(
		final UUID customerScheduledJobId,
		final CustomerEntity customer,
		final ScheduledJobType jobType,
		final boolean enabled
	) {
		this.customerScheduledJobId = CompactUuid.compact(customerScheduledJobId);
		this.customer = customer;
		this.jobType = jobType;
		this.enabled = enabled;
	}

	public void changeEnabled(final boolean enabled) {
		this.enabled = enabled;
	}
}
