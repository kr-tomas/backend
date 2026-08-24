package kr.ai.tomas.customer.application.service;

import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.ReliableEventPublisher;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.in.FindCustomerUseCase;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.port.in.FindScheduledJobRecipientsUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.customer.application.port.out.CustomerPort;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.application.result.AutoTradingSettingResult;
import kr.ai.tomas.customer.application.result.BrokerCredentialResult;
import kr.ai.tomas.customer.application.result.LlmSettingResult;
import kr.ai.tomas.customer.application.result.ScheduledJobRecipientResult;
import kr.ai.tomas.customer.event.BrokerCredentialRegisteredEvent;
import lombok.RequiredArgsConstructor;

/** 고객 등록 정보와 정기 작업 구독을 관리합니다. */
@UseCase
@RequiredArgsConstructor
@Transactional
public class CustomerService implements
	ManageCustomerUseCase, FindScheduledJobRecipientsUseCase, FindCustomerUseCase, FindCustomerConfigurationUseCase {
	private final CustomerPort customerPort;
	private final ReliableEventPublisher eventPublisher;

	@Override
	public ObjectId registerCustomer(final ManageCustomerCommand.RegisterCustomer command) {
		return customerPort.registerCustomer(command);
	}

	@Override
	public void registerBroker(final ManageCustomerCommand.RegisterBroker command) {
		customerPort.registerBroker(command);
		eventPublisher.publish(new BrokerCredentialRegisteredEvent(command.customerId(), command.brokerCode()));
	}

	@Override
	public void registerLlm(final ManageCustomerCommand.RegisterLlm command) {
		customerPort.registerLlm(command);
	}

	@Override
	public void changeAutoTradingLlm(final ManageCustomerCommand.ChangeAutoTradingLlm command) {
		customerPort.changeAutoTradingLlm(command);
	}

	@Override
	public void changeScheduledJobSubscription(final ManageCustomerCommand.ChangeScheduledJobSubscription command) {
		customerPort.changeScheduledJobSubscription(command);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ScheduledJobRecipientResult> findMacroeconomicReportRecipients() {
		return customerPort.findMacroeconomicReportRecipients();
	}

	@Override
	@Transactional(readOnly = true)
	public CustomerResult findCustomer(final ObjectId customerId) {
		return customerPort.findCustomer(customerId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<CustomerResult> findCustomers() {
		return customerPort.findCustomers();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<CustomerResult> findLatestCustomer() {
		return customerPort.findLatestCustomer();
	}

	@Override
	@Transactional(readOnly = true)
	public BrokerCredentialResult findLatestBrokerCredential(final String brokerCode) {
		return customerPort.findLatestBrokerCredential(brokerCode);
	}

	@Override
	@Transactional(readOnly = true)
	public LlmSettingResult findLatestLlmSetting(final String provider) {
		return customerPort.findLatestLlmSetting(provider);
	}

	@Override
	@Transactional(readOnly = true)
	public AutoTradingSettingResult findLatestAutoTradingSetting() {
		return customerPort.findLatestAutoTradingSetting();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<BrokerCredentialResult> findBrokerCredential(final String brokerCode) {
		return customerPort.findBrokerCredential(brokerCode);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<BrokerCredentialResult> findBrokerCredential(
		final ObjectId customerId,
		final String brokerCode
	) {
		return customerPort.findBrokerCredential(customerId, brokerCode);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<LlmSettingResult> findLlmSetting(final String provider) {
		return customerPort.findLlmSetting(provider);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<LlmSettingResult> findLlmSetting(final ObjectId customerId, final String provider) {
		return customerPort.findLlmSetting(customerId, provider);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<AutoTradingSettingResult> findAutoTradingSetting() {
		return customerPort.findAutoTradingSetting();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<AutoTradingSettingResult> findAutoTradingSetting(final ObjectId customerId) {
		return customerPort.findAutoTradingSetting(customerId);
	}
}
