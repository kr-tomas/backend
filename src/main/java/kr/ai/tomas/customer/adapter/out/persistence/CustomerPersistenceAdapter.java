package kr.ai.tomas.customer.adapter.out.persistence;

import static kr.ai.tomas.customer.domain.exception.CustomerErrorCode.*;

import java.util.List;
import java.util.UUID;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.persistence.CompactUuid;
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerBrokerEntity;
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerEntity;
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerScheduledJobEntity;
import kr.ai.tomas.customer.adapter.out.persistence.repository.CustomerJpaRepository;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.out.CustomerPort;
import kr.ai.tomas.customer.application.result.ScheduledJobRecipientResult;
import kr.ai.tomas.customer.domain.exception.CustomerException;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Adapter(type = AdapterType.OUT)
public class CustomerPersistenceAdapter implements CustomerPort {
	private final CustomerJpaRepository customerRepository;

	@Override
	public UUID registerCustomer(final ManageCustomerCommand.RegisterCustomer command) {
		final UUID customerId = UUID.randomUUID();
		customerRepository.save(CustomerEntity.builder()
			.customerId(customerId)
			.emailAddress(command.emailAddress())
			.build());
		return customerId;
	}

	@Override
	public void registerBroker(final ManageCustomerCommand.RegisterBroker command) {
		final CustomerEntity customer = findCustomer(command.customerId());
		customer.registerBroker(CustomerBrokerEntity.builder()
			.customerBrokerId(UUID.randomUUID())
			.customer(customer)
			.brokerCode(command.brokerCode())
			.clientId(command.clientId())
			.clientSecret(command.clientSecret())
			.build());
	}

	@Override
	public void changeScheduledJobSubscription(
		final ManageCustomerCommand.ChangeScheduledJobSubscription command
	) {
		final CustomerEntity customer = findCustomer(command.customerId());
		customer.changeScheduledJob(CustomerScheduledJobEntity.builder()
			.customerScheduledJobId(UUID.randomUUID())
			.customer(customer)
			.jobType(command.jobType())
			.enabled(command.enabled())
			.build());
	}

	@Override
	public List<ScheduledJobRecipientResult> findMacroeconomicReportRecipients() {
		final ScheduledJobType jobType = ScheduledJobType.MACROECONOMIC_REPORT;
		return customerRepository.findSubscribedCustomers(jobType).stream()
			.map(customer -> ScheduledJobRecipientResult.builder()
				.customerId(CompactUuid.hyphenate(customer.getCustomerId()))
				.emailAddress(customer.getEmailAddress())
				.build())
			.toList();
	}

	private CustomerEntity findCustomer(final UUID customerId) {
		return customerRepository.findById(CompactUuid.compact(customerId))
			.orElseThrow(() -> new CustomerException(CUSTOMER_NOT_FOUND));
	}
}
