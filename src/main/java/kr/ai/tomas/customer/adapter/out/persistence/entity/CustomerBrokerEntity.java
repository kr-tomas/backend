package kr.ai.tomas.customer.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.EncryptedStringConverter;
import kr.ai.tomas.customer.domain.CustomerBrokerId;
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
	@EmbeddedId
	private CustomerBrokerId id;
	@MapsId("customerId")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false, columnDefinition = "CHAR(32)")
	private CustomerEntity customer;
	@Column(name = "client_id", nullable = false, length = 512)
	@Convert(converter = EncryptedStringConverter.class)
	private String clientId;
	@Column(name = "client_secret", nullable = false, length = 1024)
	@Convert(converter = EncryptedStringConverter.class)
	private String clientSecret;

	@Builder
	private CustomerBrokerEntity(
		final CustomerEntity customer,
		final String brokerCode,
		final String clientId,
		final String clientSecret
	) {
		this.id = new CustomerBrokerId(customer.getCustomerId(), brokerCode);
		this.customer = customer;
		this.clientId = clientId;
		this.clientSecret = clientSecret;
	}

	public String getBrokerCode() {
		return id.broker();
	}

	/** 변경 가능한 증권사 인증 정보를 교체합니다. */
	public void changeCredentialsFrom(final CustomerBrokerEntity broker) {
		this.clientId = broker.clientId;
		this.clientSecret = broker.clientSecret;
	}
}
