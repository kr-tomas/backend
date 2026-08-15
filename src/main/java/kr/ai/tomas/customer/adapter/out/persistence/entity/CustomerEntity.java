package kr.ai.tomas.customer.adapter.out.persistence.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.CompactUuid;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 정기 작업 결과를 수신하는 고객 Entity입니다. */
@Getter
@Entity
@Table(name = "customer", schema = "CUST")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerEntity extends AuditableEntity {
	@Id
	@Column(name = "customer_id", columnDefinition = "CHAR(32)")
	private String customerId;
	@Column(name = "email_address", nullable = false, unique = true, length = 320)
	private String emailAddress;

	@Builder
	private CustomerEntity(final UUID customerId, final String emailAddress) {
		this.customerId = CompactUuid.compact(customerId);
		this.emailAddress = emailAddress;
	}
}
