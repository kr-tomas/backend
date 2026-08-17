package kr.ai.tomas.customer.adapter.out.persistence;

import static kr.ai.tomas.customer.domain.exception.CustomerErrorCode.*;

import java.util.List;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.persistence.ObjectIdGenerator;
import kr.ai.tomas.common.persistence.TimestampMode;
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerBrokerEntity;
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerEntity;
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerScheduledJobEntity;
import kr.ai.tomas.customer.adapter.out.persistence.repository.CustomerJpaRepository;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.out.CustomerPort;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.application.result.ScheduledJobRecipientResult;
import kr.ai.tomas.customer.domain.exception.CustomerException;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Adapter(type = AdapterType.OUT)
public class CustomerPersistenceAdapter implements CustomerPort {
	private static final String SERVICE_CODE = "CUST";
	private static final String CUSTOMER_CATEGORY_CODE = "CSTM";

	private final ObjectIdGenerator objectIdGenerator;
	private final CustomerJpaRepository customerRepository;

	@Override
	public ObjectId registerCustomer(final ManageCustomerCommand.RegisterCustomer command) {
		final ObjectId customerId = objectIdGenerator.generate(
			SERVICE_CODE, CUSTOMER_CATEGORY_CODE, TimestampMode.VISIBLE);
		customerRepository.save(CustomerEntity.builder()
			.customerId(customerId)
			.emailAddress(command.emailAddress())
			.build());
		return customerId;
	}

	@Override
	public void registerBroker(final ManageCustomerCommand.RegisterBroker command) {
		final CustomerEntity customer = requireCustomer(command.customerId());
		customer.registerBroker(CustomerBrokerEntity.builder()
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
		final CustomerEntity customer = requireCustomer(command.customerId());
		customer.changeScheduledJob(CustomerScheduledJobEntity.builder()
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
				.customerId(ObjectId.of(customer.getCustomerId()))
				.emailAddress(customer.getEmailAddress())
				.build())
			.toList();
	}

	@Override
	public CustomerResult findCustomer(final ObjectId customerId) {
		final CustomerEntity customer = requireCustomer(customerId);
		return CustomerResult.builder()
			.customerId(ObjectId.of(customer.getCustomerId()))
			.emailAddress(customer.getEmailAddress())
			.brokers(customer.getBrokers().values().stream()
				.map(broker -> CustomerResult.Broker.builder()
					.brokerCode(broker.getBrokerCode())
					.build())
				.toList())
			.scheduledJobs(customer.getScheduledJobs().values().stream()
				.map(job -> CustomerResult.ScheduledJob.builder()
					.jobType(job.getJobType())
					.enabled(job.isEnabled())
					.build())
				.toList())
			.build();
	}

	private CustomerEntity requireCustomer(final ObjectId customerId) {
		return customerRepository.findById(customerId.value())
			.orElseThrow(() -> new CustomerException(CUSTOMER_NOT_FOUND));
	}
}
