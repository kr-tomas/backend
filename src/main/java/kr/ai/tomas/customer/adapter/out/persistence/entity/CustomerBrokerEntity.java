package kr.ai.tomas.customer.adapter.out.persistence.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.CompactUuid;
import kr.ai.tomas.common.persistence.EncryptedStringConverter;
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
	@Column(name = "customer_broker_id", columnDefinition = "CHAR(32)")
	private String customerBrokerId;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false, columnDefinition = "CHAR(32)")
	private CustomerEntity customer;
	@Column(name = "broker", nullable = false, length = 20)
	private String brokerCode;
	@Column(name = "client_id", nullable = false, length = 512)
	@Convert(converter = EncryptedStringConverter.class)
	private String clientId;
	@Column(name = "client_secret", nullable = false, length = 1024)
	@Convert(converter = EncryptedStringConverter.class)
	private String clientSecret;

	@Builder
	private CustomerBrokerEntity(
		final UUID customerBrokerId,
		final CustomerEntity customer,
		final String brokerCode,
		final String clientId,
		final String clientSecret
	) {
		this.customerBrokerId = CompactUuid.compact(customerBrokerId);
		this.customer = customer;
		this.brokerCode = brokerCode;
		this.clientId = clientId;
		this.clientSecret = clientSecret;
	}

	/** 변경 가능한 증권사 인증 정보를 교체합니다. */
	public void changeCredentialsFrom(final CustomerBrokerEntity broker) {
		this.clientId = broker.clientId;
		this.clientSecret = broker.clientSecret;
	}
}
