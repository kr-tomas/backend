package kr.ai.tomas.customer.application.port.in;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.result.AutoTradingSettingResult;
import kr.ai.tomas.customer.application.result.BrokerCredentialResult;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.application.result.LlmSettingResult;

import java.util.Optional;

/** 외부 API 호출에 사용할 Customer 설정을 조회합니다. */
public interface FindCustomerConfigurationUseCase {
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
