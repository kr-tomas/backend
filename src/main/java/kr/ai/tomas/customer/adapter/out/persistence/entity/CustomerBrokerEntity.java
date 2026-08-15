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

/** 고객이 등록한 증권사 Open API 식별자 Entity입니다. */
@Getter
@Entity
@Table(name = "customer_broker", schema = "CUST")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerBrokerEntity extends AuditableEntity {
	@Id
	@Column(name = "open_api_id", length = 100)
	private String openApiId;
	@Column(name = "customer_id", nullable = false, columnDefinition = "CHAR(32)")
	private String customerId;
	@Column(name = "broker", nullable = false, length = 20)
	private String brokerCode;

	@Builder
	private CustomerBrokerEntity(final UUID customerId, final String brokerCode, final String openApiId) {
		this.openApiId = openApiId;
		this.customerId = CompactUuid.compact(customerId);
		this.brokerCode = brokerCode;
	}
}
