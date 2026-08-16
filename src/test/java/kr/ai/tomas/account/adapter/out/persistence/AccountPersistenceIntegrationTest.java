package kr.ai.tomas.account.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.account.application.port.in.ManageAccountUseCase;
import kr.ai.tomas.account.adapter.out.persistence.repository.AccountJpaRepository;
import kr.ai.tomas.account.adapter.out.persistence.repository.AccountTransactionJpaRepository;
import kr.ai.tomas.account.domain.exception.AccountErrorCode;
import kr.ai.tomas.account.domain.exception.AccountException;
import kr.ai.tomas.account.domain.type.Market;
import kr.ai.tomas.common.currency.Currency;

@Transactional
@SpringBootTest
class AccountPersistenceIntegrationTest {
	private static final UUID UNKNOWN_ACCOUNT_ID =
		UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
	private static final UUID TRANSACTION_ID =
		UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");
	private static final String ACCOUNT_NUMBER = "12345678901234567890";
	private static final String VIRTUAL_ACCOUNT_NUMBER = "98765432109876543210";

	@Autowired
	ManageAccountUseCase manageAccountUseCase;
	@Autowired
	JdbcTemplate jdbcTemplate;
	@Autowired
	AccountJpaRepository accountRepository;
	@Autowired
	AccountTransactionJpaRepository transactionRepository;
	@Autowired
	EntityManager entityManager;

	@BeforeEach
	void setUp() {
		jdbcTemplate.update("DELETE FROM ACCT.account_transaction");
		jdbcTemplate.update("DELETE FROM ACCT.account_holding");
		jdbcTemplate.update("DELETE FROM ACCT.toss_brokerage_account");
		jdbcTemplate.update("DELETE FROM ACCT.virtual_account");
		jdbcTemplate.update("DELETE FROM ACCT.account");
	}

	@Test
	void 실제계좌와_가상계좌를_구분하고_가상계좌_거래에_가상계좌_자신의_번호를_저장한다() {
		final UUID brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final UUID virtualAccountId = manageAccountUseCase.registerVirtual(virtualCommand(brokerageAccountId));

		manageAccountUseCase.saveHolding(ManageAccountCommand.SaveHolding.builder()
			.accountId(virtualAccountId)
			.market(Market.KOSPI)
			.symbol("005930")
			.quantity(BigDecimal.TEN)
			.averagePrice(BigDecimal.valueOf(70000))
			.currency(Currency.KRW)
			.build());
		manageAccountUseCase.recordTransaction(ManageAccountCommand.RecordTransaction.builder()
			.transactionId(TRANSACTION_ID)
			.accountId(virtualAccountId)
			.brokerTransactionId("toss-transaction-1")
			.transactionType("BUY")
			.market(Market.KOSPI)
			.symbol("005930")
			.quantity(BigDecimal.ONE)
			.unitPrice(BigDecimal.valueOf(76000))
			.amount(BigDecimal.valueOf(76000))
			.currency(Currency.KRW)
			.transactedAt(Instant.parse("2026-08-13T00:00:00Z"))
			.build());
		manageAccountUseCase.recordTransaction(ManageAccountCommand.RecordTransaction.builder()
			.transactionId(UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee"))
			.accountId(brokerageAccountId)
			.brokerTransactionId("toss-transaction-2")
			.transactionType("DEPOSIT")
			.amount(BigDecimal.valueOf(100_000))
			.currency(Currency.KRW)
			.transactedAt(Instant.parse("2026-08-13T01:00:00Z"))
			.build());

		final Map<String, Object> brokerageAccount = jdbcTemplate.queryForMap(
			"SELECT broker, account_number FROM ACCT.account WHERE account_id = ?",
			compact(brokerageAccountId));
		assertThat(brokerageAccount).containsEntry("BROKER", "TOSS");
		assertThat(brokerageAccount.get("ACCOUNT_NUMBER")).asString().doesNotContain(ACCOUNT_NUMBER);
		assertThat(jdbcTemplate.queryForObject(
			"SELECT account_sequence FROM ACCT.toss_brokerage_account WHERE account_id = ?",
			Integer.class, compact(brokerageAccountId))).isEqualTo(1);
		final Map<String, Object> virtualAccount = jdbcTemplate.queryForMap(
			"SELECT brokerage_account_id, account_number FROM ACCT.virtual_account WHERE account_id = ?",
			compact(virtualAccountId));
		assertThat(virtualAccount).containsEntry("BROKERAGE_ACCOUNT_ID", compact(brokerageAccountId));
		assertThat(virtualAccount.get("ACCOUNT_NUMBER")).asString().doesNotContain(VIRTUAL_ACCOUNT_NUMBER);
		assertThat(jdbcTemplate.queryForMap(
			"SELECT market, symbol FROM ACCT.account_holding WHERE account_id = ?",
			compact(virtualAccountId)))
			.containsEntry("MARKET", "KOSPI")
			.containsEntry("SYMBOL", "005930");
		final Map<String, Object> transaction = jdbcTemplate.queryForMap(
			"SELECT account_number, market, symbol FROM ACCT.account_transaction WHERE transaction_id = ?",
			compact(TRANSACTION_ID));
		assertThat(transaction)
			.containsEntry("MARKET", "KOSPI")
			.containsEntry("SYMBOL", "005930");
		assertThat(transaction.get("ACCOUNT_NUMBER")).asString().doesNotContain(VIRTUAL_ACCOUNT_NUMBER);

		entityManager.clear();
		assertThat(accountRepository.findById(compact(brokerageAccountId)))
			.get()
			.extracting("accountNumber")
			.isEqualTo(ACCOUNT_NUMBER);
		assertThat(transactionRepository.findById(compact(TRANSACTION_ID)))
			.get()
			.extracting("accountNumber")
			.isEqualTo(VIRTUAL_ACCOUNT_NUMBER);
	}

	@Test
	void 일반_증권사_실제계좌를_등록한다() {
		final UUID accountId = manageAccountUseCase.registerBrokerage(ManageAccountCommand.RegisterBrokerage.builder()
			.broker("KIWOOM")
			.accountNumber(ACCOUNT_NUMBER)
			.accountName("키움 계좌")
			.registeredAmount(BigDecimal.valueOf(1_000_000))
			.currency(Currency.KRW)
			.build());

		final Map<String, Object> account = jdbcTemplate.queryForMap(
			"SELECT broker, account_number FROM ACCT.account WHERE account_id = ?",
			compact(accountId));
		assertThat(account).containsEntry("BROKER", "KIWOOM");
		assertThat(account.get("ACCOUNT_NUMBER")).asString().doesNotContain(ACCOUNT_NUMBER);
	}

	@Test
	void 가상계좌를_다른_가상계좌에_연결하지_않는다() {
		final UUID brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final UUID virtualAccountId = manageAccountUseCase.registerVirtual(virtualCommand(brokerageAccountId));

		assertThatThrownBy(() -> manageAccountUseCase.registerVirtual(virtualCommand(virtualAccountId)))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.ACCOUNT_NOT_FOUND.getCode());
	}

	@Test
	void 등록되지_않은_실제계좌로_가상계좌를_만들지_않는다() {
		assertThatThrownBy(() -> manageAccountUseCase.registerVirtual(virtualCommand(UNKNOWN_ACCOUNT_ID)))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.ACCOUNT_NOT_FOUND.getCode());
	}

	@Test
	void 가상계좌_번호가_20자를_초과하면_등록하지_않는다() {
		final UUID brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final ManageAccountCommand.RegisterVirtual command = ManageAccountCommand.RegisterVirtual.builder()
			.brokerageAccountId(brokerageAccountId)
			.accountNumber("123456789012345678901")
			.accountName("전략 계좌")
			.registeredAmount(BigDecimal.valueOf(500_000))
			.currency(Currency.KRW)
			.build();

		assertThatThrownBy(() -> manageAccountUseCase.registerVirtual(command))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_NUMBER_TOO_LONG.getCode());
	}

	@Test
	void 존재하지_않는_계좌로_보유종목을_저장하지_않는다() {
		assertThatThrownBy(() -> manageAccountUseCase.saveHolding(ManageAccountCommand.SaveHolding.builder()
			.accountId(UNKNOWN_ACCOUNT_ID)
			.market(Market.KOSPI)
			.symbol("005930")
			.quantity(BigDecimal.TEN)
			.averagePrice(BigDecimal.valueOf(70000))
			.currency(Currency.KRW)
			.build()))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.ACCOUNT_NOT_FOUND.getCode());
	}

	@Test
	void 존재하지_않는_계좌로_거래내역을_저장하지_않는다() {
		assertThatThrownBy(() -> manageAccountUseCase.recordTransaction(ManageAccountCommand.RecordTransaction.builder()
			.transactionId(TRANSACTION_ID)
			.accountId(UNKNOWN_ACCOUNT_ID)
			.brokerTransactionId("toss-transaction-1")
			.transactionType("DEPOSIT")
			.amount(BigDecimal.valueOf(100_000))
			.currency(Currency.KRW)
			.transactedAt(Instant.parse("2026-08-13T01:00:00Z"))
			.build()))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.ACCOUNT_NOT_FOUND.getCode());
	}

	private ManageAccountCommand.RegisterTossBrokerage tossBrokerageCommand() {
		return ManageAccountCommand.RegisterTossBrokerage.builder()
			.accountNumber(ACCOUNT_NUMBER)
			.accountSequence(1)
			.accountName("실제 계좌")
			.registeredAmount(BigDecimal.valueOf(1_000_000))
			.currency(Currency.KRW)
			.build();
	}

	private ManageAccountCommand.RegisterVirtual virtualCommand(final UUID brokerageAccountId) {
		return ManageAccountCommand.RegisterVirtual.builder()
			.brokerageAccountId(brokerageAccountId)
			.accountNumber(VIRTUAL_ACCOUNT_NUMBER)
			.accountName("전략 계좌")
			.registeredAmount(BigDecimal.valueOf(500_000))
			.currency(Currency.KRW)
			.build();
	}

	private String compact(final UUID id) {
		return id.toString().replace("-", "");
	}
}
