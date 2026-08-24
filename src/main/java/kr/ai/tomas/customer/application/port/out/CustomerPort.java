package kr.ai.tomas.customer.application.port.out;

import java.util.List;
import java.util.Optional;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.application.result.AutoTradingSettingResult;
import kr.ai.tomas.customer.application.result.BrokerCredentialResult;
import kr.ai.tomas.customer.application.result.LlmSettingResult;
import kr.ai.tomas.customer.application.result.ScheduledJobRecipientResult;

/** 고객, 증권사 등록과 정기 작업 구독 저장소를 추상화합니다. */
public interface CustomerPort {
	ObjectId registerCustomer(ManageCustomerCommand.RegisterCustomer command);

	void registerBroker(ManageCustomerCommand.RegisterBroker command);

	void registerLlm(ManageCustomerCommand.RegisterLlm command);

	void changeAutoTradingLlm(ManageCustomerCommand.ChangeAutoTradingLlm command);

	void changeScheduledJobSubscription(ManageCustomerCommand.ChangeScheduledJobSubscription command);

	List<ScheduledJobRecipientResult> findMacroeconomicReportRecipients();

	CustomerResult findCustomer(ObjectId customerId);

	List<CustomerResult> findCustomers();

	Optional<CustomerResult> findLatestCustomer();

	BrokerCredentialResult findLatestBrokerCredential(String brokerCode);

	LlmSettingResult findLatestLlmSetting(String provider);

	AutoTradingSettingResult findLatestAutoTradingSetting();

	Optional<BrokerCredentialResult> findBrokerCredential(String brokerCode);

	Optional<BrokerCredentialResult> findBrokerCredential(ObjectId customerId, String brokerCode);

	Optional<LlmSettingResult> findLlmSetting(String provider);

	Optional<LlmSettingResult> findLlmSetting(ObjectId customerId, String provider);

	Optional<AutoTradingSettingResult> findAutoTradingSetting();

	Optional<AutoTradingSettingResult> findAutoTradingSetting(ObjectId customerId);
}
