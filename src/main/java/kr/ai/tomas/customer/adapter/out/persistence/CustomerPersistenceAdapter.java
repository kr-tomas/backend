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
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerScheduledJobId;
import kr.ai.tomas.customer.adapter.out.persistence.repository.CustomerBrokerJpaRepository;
import kr.ai.tomas.customer.adapter.out.persistence.repository.CustomerJpaRepository;
import kr.ai.tomas.customer.adapter.out.persistence.repository.CustomerScheduledJobJpaRepository;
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
	private final CustomerBrokerJpaRepository customerBrokerRepository;
	private final CustomerScheduledJobJpaRepository scheduledJobRepository;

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
		validateCustomer(command.customerId());
		customerBrokerRepository.save(CustomerBrokerEntity.builder()
			.customerId(command.customerId())
			.brokerCode(command.brokerCode())
			.openApiId(command.openApiId())
			.build());
	}

	@Override
	public void changeScheduledJobSubscription(
		final ManageCustomerCommand.ChangeScheduledJobSubscription command
	) {
		validateCustomer(command.customerId());
		final CustomerScheduledJobId id = CustomerScheduledJobId.builder()
			.customerId(CompactUuid.compact(command.customerId()))
			.jobType(command.jobType())
			.build();
		final CustomerScheduledJobEntity subscription = scheduledJobRepository.findById(id)
			.orElseGet(() -> CustomerScheduledJobEntity.builder()
				.customerId(command.customerId())
				.jobType(command.jobType())
				.enabled(command.enabled())
				.build());
		subscription.changeEnabled(command.enabled());
		scheduledJobRepository.save(subscription);
	}

	@Override
	public List<ScheduledJobRecipientResult> findMacroeconomicReportRecipients() {
		final ScheduledJobType jobType = ScheduledJobType.MACROECONOMIC_REPORT;
		final List<String> customerIds = scheduledJobRepository.findEnabledCustomerIds(jobType);
		return customerRepository.findAllById(customerIds).stream()
			.map(customer -> ScheduledJobRecipientResult.builder()
				.customerId(CompactUuid.hyphenate(customer.getCustomerId()))
				.emailAddress(customer.getEmailAddress())
				.build())
			.toList();
	}

	private void validateCustomer(final UUID customerId) {
		if (!customerRepository.existsById(CompactUuid.compact(customerId))) {
			throw new CustomerException(CUSTOMER_NOT_FOUND);
		}
	}
}
