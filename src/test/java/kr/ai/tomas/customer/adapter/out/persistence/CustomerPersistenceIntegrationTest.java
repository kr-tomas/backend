package kr.ai.tomas.customer.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.in.FindCustomerUseCase;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.port.in.FindScheduledJobRecipientsUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.domain.exception.CustomerErrorCode;
import kr.ai.tomas.customer.domain.exception.CustomerException;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;

@Transactional
@SpringBootTest(properties = "database.encryption-key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
class CustomerPersistenceIntegrationTest {
	private static final ObjectId UNKNOWN_CUSTOMER_ID =
		ObjectId.of("CUST-CSTM-20260813000000-aaaaaaaaaaa");

	@Autowired
	ManageCustomerUseCase manageCustomerUseCase;
	@Autowired
	FindScheduledJobRecipientsUseCase findRecipientsUseCase;
	@Autowired
	FindCustomerUseCase findCustomerUseCase;
	@Autowired
	FindCustomerConfigurationUseCase findCustomerConfigurationUseCase;
	@Autowired
	JdbcTemplate jdbcTemplate;
	@Autowired
	EntityManager entityManager;

	@BeforeEach
	void setUp() {
		jdbcTemplate.update("DELETE FROM CUST.customer_auto_trading");
		jdbcTemplate.update("DELETE FROM CUST.customer_llm");
		jdbcTemplate.update("DELETE FROM CUST.customer_scheduled_job");
		jdbcTemplate.update("DELETE FROM CUST.customer_broker");
		jdbcTemplate.update("DELETE FROM CUST.customer");
	}

	@Test
	void LLM과_자동매매_설정을_암호화해_저장하고_조회한다() {
		final ObjectId customerId = registerCustomer("customer@example.com");
		manageCustomerUseCase.registerLlm(new ManageCustomerCommand.RegisterLlm(
			customerId, "CHATGPT", "secret-api-key", "gpt-5"));
		manageCustomerUseCase.changeAutoTradingLlm(new ManageCustomerCommand.ChangeAutoTradingLlm(
			customerId, "CHATGPT"));
		entityManager.flush();
		entityManager.clear();

		assertThat(jdbcTemplate.queryForObject(
			"SELECT api_key FROM CUST.customer_llm WHERE customer_id = ?",
			String.class, customerId.value())).doesNotContain("secret-api-key");
		assertThat(findCustomerConfigurationUseCase.findLlmSetting("CHATGPT"))
			.get().satisfies(setting -> {
				assertThat(setting.apiKey()).isEqualTo("secret-api-key");
				assertThat(setting.model()).isEqualTo("gpt-5");
			});
		assertThat(findCustomerConfigurationUseCase.findAutoTradingSetting())
			.get().extracting("customerId", "provider")
			.containsExactly(customerId, "CHATGPT");
		assertThat(findCustomerConfigurationUseCase.findLatestLlmSetting("CHATGPT"))
			.extracting("customerId", "apiKey", "model")
			.containsExactly(customerId, "secret-api-key", "gpt-5");
		assertThat(findCustomerConfigurationUseCase.findLatestAutoTradingSetting())
			.extracting("customerId", "provider")
			.containsExactly(customerId, "CHATGPT");
	}

	@Test
	void 고객별로_증권사와_LLM_자동매매_설정을_조회한다() {
		final ObjectId firstCustomerId = registerCustomer("first@example.com");
		final ObjectId secondCustomerId = registerCustomer("second@example.com");
		registerBroker(firstCustomerId, "first-client-id", "first-client-secret");
		registerLlm(firstCustomerId, "first-api-key", "gpt-first");
		manageCustomerUseCase.changeAutoTradingLlm(
			new ManageCustomerCommand.ChangeAutoTradingLlm(firstCustomerId, "CHATGPT"));

		assertThat(findCustomerConfigurationUseCase.findBrokerCredential(firstCustomerId, "TOSS"))
			.get().extracting("customerId", "clientId")
			.containsExactly(firstCustomerId, "first-client-id");
		assertThat(findCustomerConfigurationUseCase.findLlmSetting(firstCustomerId, "CHATGPT"))
			.get().extracting("customerId", "model")
			.containsExactly(firstCustomerId, "gpt-first");
		assertThat(findCustomerConfigurationUseCase.findAutoTradingSetting(firstCustomerId))
			.get().extracting("customerId", "provider")
			.containsExactly(firstCustomerId, "CHATGPT");
		assertThat(findCustomerConfigurationUseCase.findBrokerCredential(secondCustomerId, "TOSS")).isEmpty();
		assertThat(findCustomerConfigurationUseCase.findLlmSetting(secondCustomerId, "CHATGPT")).isEmpty();
		assertThat(findCustomerConfigurationUseCase.findAutoTradingSetting(secondCustomerId)).isEmpty();
	}

	@Test
	void 같은_LLM을_다시_등록하면_행을_유지하고_설정을_교체한다() {
		final ObjectId customerId = registerCustomer("customer@example.com");
		registerLlm(customerId, "old-api-key", "old-model");
		entityManager.flush();

		registerLlm(customerId, "new-api-key", "new-model");
		entityManager.flush();
		entityManager.clear();

		assertThat(jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM CUST.customer_llm WHERE customer_id = ? AND provider = ?",
			Integer.class, customerId.value(), "CHATGPT")).isEqualTo(1);
		assertThat(findCustomerConfigurationUseCase.findLlmSetting("CHATGPT"))
			.get().extracting("apiKey", "model")
			.containsExactly("new-api-key", "new-model");
	}

	@Test
	void 고객과_증권사_인증정보를_등록한다() {
		final ObjectId customerId = registerCustomer("customer@example.com");

		manageCustomerUseCase.registerBroker(ManageCustomerCommand.RegisterBroker.builder()
			.customerId(customerId)
			.brokerCode("TOSS")
			.clientId("toss-client-id")
			.clientSecret("toss-client-secret")
			.build());
		entityManager.flush();

		final var stored = jdbcTemplate.queryForMap(
			"SELECT customer_id, broker, client_id, client_secret "
				+ "FROM CUST.customer_broker WHERE customer_id = ?",
			customerId.value());
		assertThat(stored)
			.containsEntry("CUSTOMER_ID", customerId.value())
			.containsEntry("BROKER", "TOSS");
		assertThat(jdbcTemplate.queryForObject(
			"SELECT email_address FROM CUST.customer WHERE customer_id = ?",
			String.class, customerId.value())).doesNotContain("customer@example.com");
		assertThat(stored.get("CLIENT_ID")).asString().doesNotContain("toss-client-id");
		assertThat(stored.get("CLIENT_SECRET")).asString().doesNotContain("toss-client-secret");
		assertThat(findCustomerConfigurationUseCase.findLatestBrokerCredential("TOSS"))
			.extracting("customerId", "clientId", "clientSecret")
			.containsExactly(customerId, "toss-client-id", "toss-client-secret");
	}

	@Test
	void 최근_등록한_이메일을_조회한다() {
		final ObjectId customerId = registerCustomer("customer@example.com");

		assertThat(findCustomerConfigurationUseCase.findLatestCustomer())
			.get().extracting("customerId", "emailAddress")
			.containsExactly(customerId, "customer@example.com");
	}

	@Test
	void 등록된_고객_목록을_조회한다() {
		final ObjectId firstCustomerId = registerCustomer("first@example.com");
		final ObjectId secondCustomerId = registerCustomer("second@example.com");

		assertThat(findCustomerUseCase.findCustomers())
			.extracting(CustomerResult::customerId)
			.containsExactly(firstCustomerId, secondCustomerId);
	}

	@Test
	void 필수_설정이_없으면_빈_결과와_예외를_반환한다() {
		assertThat(findCustomerConfigurationUseCase.findLatestCustomer()).isEmpty();
		assertThat(findCustomerConfigurationUseCase.findBrokerCredential("TOSS")).isEmpty();
		assertThat(findCustomerConfigurationUseCase.findLlmSetting("CHATGPT")).isEmpty();
		assertThat(findCustomerConfigurationUseCase.findAutoTradingSetting()).isEmpty();
		assertThatThrownBy(() -> findCustomerConfigurationUseCase.findLatestBrokerCredential("TOSS"))
			.isInstanceOf(CustomerException.class);
		assertThatThrownBy(() -> findCustomerConfigurationUseCase.findLatestLlmSetting("CHATGPT"))
			.isInstanceOf(CustomerException.class);
		assertThatThrownBy(findCustomerConfigurationUseCase::findLatestAutoTradingSetting)
			.isInstanceOf(CustomerException.class);
	}

	@Test
	void 같은_증권사를_다시_등록하면_행을_유지하고_인증정보를_교체한다() {
		final ObjectId customerId = registerCustomer("customer@example.com");
		registerBroker(customerId, "old-client-id", "old-secret");
		entityManager.flush();

		registerBroker(customerId, "new-client-id", "new-secret");
		entityManager.flush();

		final Integer rowCount = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM CUST.customer_broker WHERE customer_id = ? AND broker = ?",
			Integer.class, customerId.value(), "TOSS");
		assertThat(rowCount).isEqualTo(1);
		final var stored = jdbcTemplate.queryForMap(
			"SELECT client_id, client_secret FROM CUST.customer_broker WHERE customer_id = ?",
			customerId.value());
		assertThat(stored.get("CLIENT_ID")).asString().doesNotContain("new-client-id");
		assertThat(stored.get("CLIENT_SECRET")).asString().doesNotContain("new-secret");
	}

	@Test
	void 거시경제_리포트를_신청한_고객만_조회한다() {
		final ObjectId enabledCustomerId = registerCustomer("enabled@example.com");
		final ObjectId disabledCustomerId = registerCustomer("disabled@example.com");
		changeSubscription(enabledCustomerId, true);
		changeSubscription(disabledCustomerId, false);

		assertThat(findRecipientsUseCase.findMacroeconomicReportRecipients())
			.singleElement()
			.satisfies(recipient -> {
				assertThat(recipient.customerId()).isEqualTo(enabledCustomerId);
				assertThat(recipient.emailAddress()).isEqualTo("enabled@example.com");
			});
	}

	@Test
	void 정기_작업_신청을_해지하면_수신자에서_제외한다() {
		final ObjectId customerId = registerCustomer("customer@example.com");
		changeSubscription(customerId, true);

		changeSubscription(customerId, false);

		assertThat(findRecipientsUseCase.findMacroeconomicReportRecipients()).isEmpty();
	}

	@Test
	void 등록되지_않은_고객의_정보를_변경하지_않는다() {
		final ManageCustomerCommand.ChangeScheduledJobSubscription command =
			ManageCustomerCommand.ChangeScheduledJobSubscription.builder()
				.customerId(UNKNOWN_CUSTOMER_ID)
				.jobType(ScheduledJobType.MACROECONOMIC_REPORT)
				.enabled(true)
				.build();

		assertThatThrownBy(() -> manageCustomerUseCase.changeScheduledJobSubscription(command))
			.isInstanceOf(CustomerException.class)
			.extracting("code")
			.isEqualTo(CustomerErrorCode.CUSTOMER_NOT_FOUND.getCode());
	}

	@Test
	void 고객을_조회하면_증권사와_정기작업_구독_현황을_함께_반환한다() {
		final ObjectId customerId = registerCustomer("customer@example.com");
		registerBroker(customerId, "client-id", "client-secret");
		changeSubscription(customerId, true);

		final CustomerResult result = findCustomerUseCase.findCustomer(customerId);

		assertThat(result.customerId()).isEqualTo(customerId);
		assertThat(result.nickname()).isEqualTo("토마스");
		assertThat(result.emailAddress()).isEqualTo("customer@example.com");
		assertThat(result.brokers())
			.extracting(CustomerResult.Broker::brokerCode)
			.containsExactly("TOSS");
		assertThat(result.scheduledJobs())
			.extracting(CustomerResult.ScheduledJob::jobType, CustomerResult.ScheduledJob::enabled)
			.containsExactly(tuple(ScheduledJobType.MACROECONOMIC_REPORT, true));
	}

	@Test
	void 존재하지_않는_고객을_조회하면_예외가_발생한다() {
		assertThatThrownBy(() -> findCustomerUseCase.findCustomer(UNKNOWN_CUSTOMER_ID))
			.isInstanceOf(CustomerException.class)
			.extracting("code")
			.isEqualTo(CustomerErrorCode.CUSTOMER_NOT_FOUND.getCode());
	}

	private ObjectId registerCustomer(final String emailAddress) {
		return manageCustomerUseCase.registerCustomer(ManageCustomerCommand.RegisterCustomer.builder()
			.nickname("토마스")
			.emailAddress(emailAddress)
			.build());
	}

	private void registerBroker(
		final ObjectId customerId,
		final String clientId,
		final String clientSecret
	) {
		manageCustomerUseCase.registerBroker(ManageCustomerCommand.RegisterBroker.builder()
			.customerId(customerId)
			.brokerCode("TOSS")
			.clientId(clientId)
			.clientSecret(clientSecret)
			.build());
	}

	private void registerLlm(final ObjectId customerId, final String apiKey, final String model) {
		manageCustomerUseCase.registerLlm(new ManageCustomerCommand.RegisterLlm(
			customerId, "CHATGPT", apiKey, model));
	}

	private void changeSubscription(final ObjectId customerId, final boolean enabled) {
		manageCustomerUseCase.changeScheduledJobSubscription(
			ManageCustomerCommand.ChangeScheduledJobSubscription.builder()
				.customerId(customerId)
				.jobType(ScheduledJobType.MACROECONOMIC_REPORT)
				.enabled(enabled)
				.build());
	}
}
