package kr.ai.tomas.infrastructure.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import jakarta.persistence.EntityManager;
import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.account.application.port.in.FindAccountUseCase;
import kr.ai.tomas.account.application.port.in.ManageAccountUseCase;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.eventlog.adapter.out.persistence.EventExecutionLogPersistenceAdapter;
import kr.ai.tomas.eventlog.application.command.PrepareEventTransactionCommand;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderHistoryJpaRepository;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;

@Transactional
@ActiveProfiles("dev")
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(properties = "tomas.shell.setup.enabled=false")
class PostgreSqlPersistenceIntegrationTest {
	private static final String ENCRYPTION_KEY = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";
	private static final String ACCOUNT_NUMBER = "12345678901234567890";
	private static final ObjectId CUSTOMER_ID = ObjectId.of("CUST-CSTM-20261010000000-aaaaaaaaaaa");
	private static final String EVENT_UUID = "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa";
	private static final String ORIGINAL_EVENT_ID = "2026101012000012REPT" + EVENT_UUID + "00";

	@Container
	static final PostgreSQLContainer POSTGRESQL = new PostgreSQLContainer("postgres:17-alpine");

	@Autowired
	JdbcTemplate jdbcTemplate;
	@Autowired
	EntityManager entityManager;
	@Autowired
	ManageCustomerUseCase manageCustomerUseCase;
	@Autowired
	FindCustomerConfigurationUseCase findCustomerConfigurationUseCase;
	@Autowired
	ManageAccountUseCase manageAccountUseCase;
	@Autowired
	FindAccountUseCase findAccountUseCase;
	@Autowired
	OrderHistoryJpaRepository orderHistoryRepository;
	@Autowired
	EventExecutionLogPersistenceAdapter eventLogAdapter;

	@DynamicPropertySource
	static void configureDatabase(final DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", POSTGRESQL::getJdbcUrl);
		registry.add("spring.datasource.username", POSTGRESQL::getUsername);
		registry.add("spring.datasource.password", POSTGRESQL::getPassword);
		registry.add("database.encryption-key", () -> ENCRYPTION_KEY);
	}

	@Test
	void PostgreSQL에_마이그레이션을_적용하고_핵심_타입을_생성한다() {
		assertThat(jdbcTemplate.queryForObject(
			"SELECT version FROM flyway_schema_history WHERE success ORDER BY installed_rank DESC LIMIT 1",
			String.class)).isEqualTo("1");
		assertThat(columnType("CUST", "customer_llm", "customer_llm_id")).isEqualTo("uuid");
		assertThat(columnType("ACCT", "account", "registered_amount")).isEqualTo("numeric");
		assertThat(columnType("EVLG", "trz_event_log", "started_at")).isEqualTo("timestamp with time zone");
	}

	@Test
	void 고객_계좌_주문을_암호화하고_정밀도를_유지해_조회한다() {
		final ObjectId customerId = manageCustomerUseCase.registerCustomer(
			new ManageCustomerCommand.RegisterCustomer("토마스", "postgres@example.com"));
		manageCustomerUseCase.registerLlm(new ManageCustomerCommand.RegisterLlm(
			customerId, "CHATGPT", "secret-api-key", "gpt-5"));
		final ObjectId accountId = manageAccountUseCase.registerTossBrokerage(
			ManageAccountCommand.RegisterTossBrokerage.builder()
				.customerId(customerId)
				.accountNumber(ACCOUNT_NUMBER)
				.accountSequence(1)
				.accountName("PostgreSQL 계좌")
				.registeredAmount(new BigDecimal("1234567890.1234"))
				.currency(Currency.KRW)
				.build());
		final OrderHistoryEntity order = orderHistory();
		orderHistoryRepository.saveAndFlush(order);
		entityManager.flush();
		entityManager.clear();

		assertThat(jdbcTemplate.queryForObject(
			"SELECT api_key FROM CUST.customer_llm WHERE customer_id = ?", String.class, customerId.value()))
			.doesNotContain("secret-api-key");
		assertThat(jdbcTemplate.queryForObject(
			"SELECT account_number FROM TRAD.order_history WHERE client_order_id = ?",
			String.class, order.getClientOrderId().value())).doesNotContain(ACCOUNT_NUMBER);
		assertThat(findCustomerConfigurationUseCase.findLlmSetting(customerId, "CHATGPT"))
			.get().extracting("apiKey").isEqualTo("secret-api-key");
		assertThat(findAccountUseCase.findAccount(customerId, accountId).registeredAmount())
			.isEqualByComparingTo("1234567890.1234");
		assertThat(orderHistoryRepository.findByBrokerOrderId("postgres-order-id"))
			.get().extracting(OrderHistoryEntity::getAccountNumber).isEqualTo(ACCOUNT_NUMBER);
	}

	@Test
	void 복합키와_시간대_타입과_고유_제약을_검증한다() {
		final EventTrace trace = EventTrace.original(new EventId(ORIGINAL_EVENT_ID));
		eventLogAdapter.saveOriginal(trace);
		eventLogAdapter.saveTransaction(PrepareEventTransactionCommand.builder()
			.trace(trace)
			.serviceCode(EventServiceCode.REPORTING)
			.eventName("PostgreSqlVerificationEvent")
			.startedAt(Instant.parse("2026-10-10T03:00:00Z"))
			.build());
		entityManager.flush();

		assertThat(jdbcTemplate.queryForObject(
			"SELECT started_at FROM EVLG.trz_event_log WHERE trz_event_id = ?", OffsetDateTime.class, EVENT_UUID)
			.toInstant()).isEqualTo(Instant.parse("2026-10-10T03:00:00Z"));
		jdbcTemplate.update("INSERT INTO CUST.customer (customer_id, nickname, email_address) VALUES (?, ?, ?)",
			CUSTOMER_ID.value(), "첫 고객", "duplicate@example.com");
		assertThatThrownBy(() -> jdbcTemplate.update(
			"INSERT INTO CUST.customer (customer_id, nickname, email_address) VALUES (?, ?, ?)",
			"CUST-CSTM-20261010000000-bbbbbbbbbbb", "두 번째 고객", "duplicate@example.com"))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void 존재하지_않는_실제계좌를_참조하면_외래키가_차단한다() {
		assertThatThrownBy(() -> jdbcTemplate.update(
			"INSERT INTO ACCT.virtual_account (account_id, brokerage_account_id, account_number, account_name, "
				+ "registered_amount, currency) VALUES (?, ?, ?, ?, ?, ?)",
			"ACCT-VACT-20261010000000-aaaaaaaaaaa", "ACCT-ACNT-20261010000000-missingmiss", "001-01-AAAAAAAA-V",
			"잘못된 계좌", BigDecimal.ZERO, "KRW"))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	private String columnType(final String schema, final String table, final String column) {
		return jdbcTemplate.queryForObject("""
			SELECT data_type
			FROM information_schema.columns
			WHERE table_schema = ? AND table_name = ? AND column_name = ?
			""", String.class, schema.toLowerCase(), table, column);
	}

	private OrderHistoryEntity orderHistory() {
		final OrderHistoryEntity order = OrderHistoryEntity.builder()
			.clientOrderId(new ClientOrderId("TOSS202610100000000000000000000001"))
			.originalEventId(ObjectId.of(EVENT_UUID))
			.transactionDate("20261010")
			.transactionTime("12000000")
			.broker("TOSS")
			.accountNumber(ACCOUNT_NUMBER)
			.market("KOSPI")
			.symbol(new Symbol("005930"))
			.side(OrderSide.BUY)
			.orderType(OrderType.LIMIT)
			.quantity(new BigDecimal("1.2345"))
			.price(new BigDecimal("70000.1234"))
			.currency(Currency.KRW)
			.build();
		order.markSuccess("postgres-order-id", Instant.parse("2026-10-10T03:00:00Z"));
		return order;
	}
}
