package kr.ai.tomas.customer.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.EncryptedStringConverter;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 고객이 등록한 LLM API 설정 Entity입니다. */
@Getter
@Entity
@Table(name = "customer_llm", schema = "CUST")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerLlmEntity extends AuditableEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "customer_llm_id", columnDefinition = "UUID")
	private java.util.UUID id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false, columnDefinition = "CHAR(36)")
	private CustomerEntity customer;
	@Column(name = "provider", nullable = false, length = 20)
	private String provider;
	@Column(name = "api_key", nullable = false, length = 1024)
	@Convert(converter = EncryptedStringConverter.class)
	private String apiKey;
	@Column(name = "model", nullable = false, length = 100)
	private String model;

	@Builder
	private CustomerLlmEntity(
		final CustomerEntity customer,
		final String provider,
		final String apiKey,
		final String model
	) {
		this.customer = customer;
		this.provider = provider;
		this.apiKey = apiKey;
		this.model = model;
	}

	public void changeSetting(final String apiKey, final String model) {
		this.apiKey = apiKey;
		this.model = model;
	}
}
