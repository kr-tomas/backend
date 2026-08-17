package kr.ai.tomas.customer.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.customer.domain.CustomerScheduledJobId;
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
	@EmbeddedId
	private CustomerScheduledJobId id;
	@MapsId("customerId")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false, columnDefinition = "CHAR(36)")
	private CustomerEntity customer;
	@Column(name = "enabled", nullable = false)
	private boolean enabled;

	@Builder
	private CustomerScheduledJobEntity(
		final CustomerEntity customer,
		final ScheduledJobType jobType,
		final boolean enabled
	) {
		this.id = new CustomerScheduledJobId(customer.getCustomerId(), jobType);
		this.customer = customer;
		this.enabled = enabled;
	}

	public ScheduledJobType getJobType() {
		return id.jobType();
	}

	public void changeEnabled(final boolean enabled) {
		this.enabled = enabled;
	}
}
