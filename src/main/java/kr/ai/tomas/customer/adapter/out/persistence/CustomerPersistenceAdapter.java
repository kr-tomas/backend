package kr.ai.tomas.customer.adapter.out.persistence;

import static kr.ai.tomas.customer.domain.exception.CustomerErrorCode.*;

import java.util.List;
import java.util.Optional;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.persistence.ObjectIdGenerator;
import kr.ai.tomas.common.persistence.TimestampMode;
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerBrokerEntity;
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerAutoTradingEntity;
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerEntity;
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerLlmEntity;
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerScheduledJobEntity;
import kr.ai.tomas.customer.adapter.out.persistence.repository.CustomerAutoTradingJpaRepository;
import kr.ai.tomas.customer.adapter.out.persistence.repository.CustomerBrokerJpaRepository;
import kr.ai.tomas.customer.adapter.out.persistence.repository.CustomerJpaRepository;
import kr.ai.tomas.customer.adapter.out.persistence.repository.CustomerLlmJpaRepository;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.out.CustomerPort;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.application.result.AutoTradingSettingResult;
import kr.ai.tomas.customer.application.result.BrokerCredentialResult;
import kr.ai.tomas.customer.application.result.LlmSettingResult;
import kr.ai.tomas.customer.application.result.ScheduledJobRecipientResult;
import kr.ai.tomas.customer.domain.CustomerBrokerId;
import kr.ai.tomas.customer.domain.exception.CustomerException;
import kr.ai.tomas.customer.domain.type.CustomerObjectIdCode;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Adapter(type = AdapterType.OUT)
public class CustomerPersistenceAdapter implements CustomerPort {
	private final ObjectIdGenerator objectIdGenerator;
	private final CustomerJpaRepository customerRepository;
	private final CustomerBrokerJpaRepository customerBrokerRepository;
	private final CustomerLlmJpaRepository customerLlmRepository;
	private final CustomerAutoTradingJpaRepository customerAutoTradingRepository;

	@Override
	public ObjectId registerCustomer(final ManageCustomerCommand.RegisterCustomer command) {
		final ObjectId customerId = objectIdGenerator.generate(CustomerObjectIdCode.CUSTOMER, TimestampMode.VISIBLE);
		customerRepository.save(CustomerEntity.builder()
			.customerId(customerId)
			.nickname(command.nickname())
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
	public void registerLlm(final ManageCustomerCommand.RegisterLlm command) {
		final CustomerEntity customer = requireCustomer(command.customerId());
		final var registeredSetting = customerLlmRepository
			.findByCustomerCustomerIdAndProvider(customer.getCustomerId(), command.provider());
		if (registeredSetting.isPresent()) {
			registeredSetting.get().changeSetting(command.apiKey(), command.model());
			return;
		}
		customerLlmRepository.save(CustomerLlmEntity.builder()
			.customer(customer)
			.provider(command.provider())
			.apiKey(command.apiKey())
			.model(command.model())
			.build());
	}

	@Override
	public void changeAutoTradingLlm(final ManageCustomerCommand.ChangeAutoTradingLlm command) {
		final CustomerEntity customer = requireCustomer(command.customerId());
		customerAutoTradingRepository.save(CustomerAutoTradingEntity.builder()
			.customer(customer)
			.llmProvider(command.provider())
			.build());
	}

	@Override
	public BrokerCredentialResult findLatestBrokerCredential(final String brokerCode) {
		return findBrokerCredential(brokerCode)
			.orElseThrow(() -> new CustomerException(BROKER_CREDENTIAL_NOT_FOUND));
	}

	@Override
	public LlmSettingResult findLatestLlmSetting(final String provider) {
		return findLlmSetting(provider)
			.orElseThrow(() -> new CustomerException(LLM_SETTING_NOT_FOUND));
	}

	@Override
	public AutoTradingSettingResult findLatestAutoTradingSetting() {
		return findAutoTradingSetting()
			.orElseThrow(() -> new CustomerException(AUTO_TRADING_SETTING_NOT_FOUND));
	}

	@Override
	public Optional<BrokerCredentialResult> findBrokerCredential(final String brokerCode) {
		return customerBrokerRepository.findFirstByIdBrokerOrderByUpdatedAtDesc(brokerCode)
			.map(credential -> new BrokerCredentialResult(ObjectId.of(credential.getCustomer().getCustomerId()),
				credential.getBrokerCode(), credential.getClientId(), credential.getClientSecret()));
	}

	@Override
	public Optional<BrokerCredentialResult> findBrokerCredential(
		final ObjectId customerId,
		final String brokerCode
	) {
		return customerBrokerRepository.findById(new CustomerBrokerId(customerId.value(), brokerCode))
			.map(credential -> new BrokerCredentialResult(customerId, credential.getBrokerCode(),
				credential.getClientId(), credential.getClientSecret()));
	}

	@Override
	public Optional<LlmSettingResult> findLlmSetting(final String provider) {
		return customerLlmRepository.findFirstByProviderOrderByUpdatedAtDesc(provider)
			.map(setting -> new LlmSettingResult(ObjectId.of(setting.getCustomer().getCustomerId()),
				setting.getProvider(), setting.getApiKey(), setting.getModel()));
	}

	@Override
	public Optional<LlmSettingResult> findLlmSetting(final ObjectId customerId, final String provider) {
		return customerLlmRepository.findByCustomerCustomerIdAndProvider(customerId.value(), provider)
			.map(setting -> new LlmSettingResult(customerId, setting.getProvider(), setting.getApiKey(),
				setting.getModel()));
	}

	@Override
	public Optional<AutoTradingSettingResult> findAutoTradingSetting() {
		return customerAutoTradingRepository.findFirstByOrderByUpdatedAtDesc()
			.map(setting -> new AutoTradingSettingResult(
				ObjectId.of(setting.getCustomerId()), setting.getLlmProvider()));
	}

	@Override
	public Optional<AutoTradingSettingResult> findAutoTradingSetting(final ObjectId customerId) {
		return customerAutoTradingRepository.findById(customerId.value())
			.map(setting -> new AutoTradingSettingResult(customerId, setting.getLlmProvider()));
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
		return toResult(requireCustomer(customerId));
	}

	@Override
	public List<CustomerResult> findCustomers() {
		return customerRepository.findAllByOrderByCreatedAtAsc().stream().map(this::toResult).toList();
	}

	@Override
	public Optional<CustomerResult> findLatestCustomer() {
		return customerRepository.findFirstByOrderByUpdatedAtDesc().map(this::toResult);
	}

	private CustomerResult toResult(final CustomerEntity customer) {
		return CustomerResult.builder()
			.customerId(ObjectId.of(customer.getCustomerId()))
			.nickname(customer.getNickname())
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
