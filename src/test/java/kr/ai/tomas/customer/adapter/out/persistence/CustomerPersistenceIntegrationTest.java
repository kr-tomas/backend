package kr.ai.tomas.customer.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;

import java.util.UUID;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.in.FindScheduledJobRecipientsUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.customer.domain.exception.CustomerErrorCode;
import kr.ai.tomas.customer.domain.exception.CustomerException;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;

@Transactional
@SpringBootTest(properties = "database.encryption-key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
class CustomerPersistenceIntegrationTest {
	private static final UUID UNKNOWN_CUSTOMER_ID =
		UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

	@Autowired
	ManageCustomerUseCase manageCustomerUseCase;
	@Autowired
	FindScheduledJobRecipientsUseCase findRecipientsUseCase;
	@Autowired
	JdbcTemplate jdbcTemplate;
	@Autowired
	EntityManager entityManager;

	@BeforeEach
	void setUp() {
		jdbcTemplate.update("DELETE FROM CUST.customer_scheduled_job");
		jdbcTemplate.update("DELETE FROM CUST.customer_broker");
		jdbcTemplate.update("DELETE FROM CUST.customer");
	}

	@Test
	void 고객과_증권사_인증정보를_등록한다() {
		final UUID customerId = registerCustomer("customer@example.com");

		manageCustomerUseCase.registerBroker(ManageCustomerCommand.RegisterBroker.builder()
			.customerId(customerId)
			.brokerCode("TOSS")
			.clientId("toss-client-id")
			.clientSecret("toss-client-secret")
			.build());
		entityManager.flush();

		final var stored = jdbcTemplate.queryForMap(
			"SELECT customer_broker_id, customer_id, broker, client_id, client_secret "
				+ "FROM CUST.customer_broker WHERE customer_id = ?",
			compact(customerId));
		assertThat(stored)
			.containsKey("CUSTOMER_BROKER_ID")
			.containsEntry("CUSTOMER_ID", compact(customerId))
			.containsEntry("BROKER", "TOSS");
		assertThat(jdbcTemplate.queryForObject(
			"SELECT email_address FROM CUST.customer WHERE customer_id = ?",
			String.class, compact(customerId))).doesNotContain("customer@example.com");
		assertThat(stored.get("CLIENT_ID")).asString().doesNotContain("toss-client-id");
		assertThat(stored.get("CLIENT_SECRET")).asString().doesNotContain("toss-client-secret");
	}

	@Test
	void 같은_증권사를_다시_등록하면_내부_ID를_유지하고_인증정보를_교체한다() {
		final UUID customerId = registerCustomer("customer@example.com");
		registerBroker(customerId, "old-client-id", "old-secret");
		entityManager.flush();
		final String customerBrokerId = jdbcTemplate.queryForObject(
			"SELECT customer_broker_id FROM CUST.customer_broker WHERE customer_id = ?",
			String.class, compact(customerId));

		registerBroker(customerId, "new-client-id", "new-secret");
		entityManager.flush();

		final var stored = jdbcTemplate.queryForMap(
			"SELECT customer_broker_id, client_id, client_secret "
				+ "FROM CUST.customer_broker WHERE customer_id = ?",
			compact(customerId));
		assertThat(stored).containsEntry("CUSTOMER_BROKER_ID", customerBrokerId);
		assertThat(stored.get("CLIENT_ID")).asString().doesNotContain("new-client-id");
		assertThat(stored.get("CLIENT_SECRET")).asString().doesNotContain("new-secret");
	}

	@Test
	void 거시경제_리포트를_신청한_고객만_조회한다() {
		final UUID enabledCustomerId = registerCustomer("enabled@example.com");
		final UUID disabledCustomerId = registerCustomer("disabled@example.com");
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
		final UUID customerId = registerCustomer("customer@example.com");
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

	private UUID registerCustomer(final String emailAddress) {
		return manageCustomerUseCase.registerCustomer(ManageCustomerCommand.RegisterCustomer.builder()
			.emailAddress(emailAddress)
			.build());
	}

	private void registerBroker(
		final UUID customerId,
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

	private void changeSubscription(final UUID customerId, final boolean enabled) {
		manageCustomerUseCase.changeScheduledJobSubscription(
			ManageCustomerCommand.ChangeScheduledJobSubscription.builder()
				.customerId(customerId)
				.jobType(ScheduledJobType.MACROECONOMIC_REPORT)
				.enabled(enabled)
				.build());
	}

	private String compact(final UUID id) {
		return id.toString().replace("-", "");
	}
}
