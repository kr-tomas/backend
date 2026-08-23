package kr.ai.tomas.customer.adapter.out.persistence.entity;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.MapKey;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.persistence.SearchableEncryptedStringConverter;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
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
	@Column(name = "customer_id", columnDefinition = "CHAR(36)")
	private String customerId;
	@Column(name = "nickname", nullable = false, length = 50)
	private String nickname;
	@Column(name = "email_address", nullable = false, unique = true, length = 1024)
	@Convert(converter = SearchableEncryptedStringConverter.class)
	private String emailAddress;
	@OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
	@MapKey(name = "id.broker")
	private final Map<String, CustomerBrokerEntity> brokers = new HashMap<>();
	@OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
	@MapKey(name = "id.jobType")
	private final Map<ScheduledJobType, CustomerScheduledJobEntity> scheduledJobs = new HashMap<>();

	@Builder
	private CustomerEntity(final ObjectId customerId, final String nickname, final String emailAddress) {
		this.customerId = customerId.value();
		this.nickname = nickname;
		this.emailAddress = emailAddress;
	}

	/** 증권사 인증 정보를 신규 등록하거나 교체합니다. */
	public void registerBroker(final CustomerBrokerEntity broker) {
		final CustomerBrokerEntity registeredBroker = brokers.get(broker.getBrokerCode());
		if (registeredBroker == null) {
			brokers.put(broker.getBrokerCode(), broker);
			return;
		}
		registeredBroker.changeCredentialsFrom(broker);
	}

	/** 고객의 정기 작업 사용 여부를 변경합니다. */
	public void changeScheduledJob(final CustomerScheduledJobEntity scheduledJob) {
		final CustomerScheduledJobEntity registeredJob = scheduledJobs.get(scheduledJob.getJobType());
		if (registeredJob == null) {
			scheduledJobs.put(scheduledJob.getJobType(), scheduledJob);
			return;
		}
		registeredJob.changeEnabled(scheduledJob.isEnabled());
	}
}
