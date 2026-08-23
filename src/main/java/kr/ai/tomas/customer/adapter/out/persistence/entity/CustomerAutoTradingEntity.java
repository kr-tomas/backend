package kr.ai.tomas.customer.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.AuditableEntity;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 고객의 자동매매 LLM 선택 Entity입니다. */
@Getter
@Entity
@Table(name = "customer_auto_trading", schema = "CUST")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerAutoTradingEntity extends AuditableEntity {
	@Id
	@Column(name = "customer_id", columnDefinition = "CHAR(36)")
	private String customerId;
	@MapsId
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false, columnDefinition = "CHAR(36)")
	private CustomerEntity customer;
	@Column(name = "llm_provider", nullable = false, length = 20)
	private String llmProvider;

	@Builder
	private CustomerAutoTradingEntity(final CustomerEntity customer, final String llmProvider) {
		this.customer = customer;
		this.llmProvider = llmProvider;
	}
}
