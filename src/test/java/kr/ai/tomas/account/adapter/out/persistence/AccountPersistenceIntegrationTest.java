package kr.ai.tomas.account.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import kr.ai.tomas.account.adapter.out.persistence.repository.AccountJpaRepository;
import kr.ai.tomas.account.adapter.out.persistence.repository.AccountTransactionJpaRepository;
import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.account.application.port.in.FindAccountUseCase;
import kr.ai.tomas.account.application.port.in.CountAccountUseCase;
import kr.ai.tomas.account.application.port.in.ManageAccountUseCase;
import kr.ai.tomas.account.application.result.AccountResult;
import kr.ai.tomas.account.domain.exception.AccountErrorCode;
import kr.ai.tomas.account.domain.exception.AccountException;
import kr.ai.tomas.account.domain.type.Market;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.ObjectId;

@Transactional
@SpringBootTest
class AccountPersistenceIntegrationTest {
	private static final ObjectId CUSTOMER_ID =
		ObjectId.of("CUST-CSTM-20260823000000-aaaaaaaaaaa");
	private static final ObjectId OTHER_CUSTOMER_ID =
		ObjectId.of("CUST-CSTM-20260823000000-bbbbbbbbbbb");
	private static final ObjectId UNKNOWN_ACCOUNT_ID =
		ObjectId.of("ACCT-ACNT-20260813000000-aaaaaaaaaaa");
	private static final ObjectId TRANSACTION_ID =
		ObjectId.of("ACCT-TRNS-20260813000000-ccccccccccc");
	private static final String ACCOUNT_NUMBER = "12345678901234567890";

	@Autowired
	ManageAccountUseCase manageAccountUseCase;
	@Autowired
	FindAccountUseCase findAccountUseCase;
	@Autowired
	CountAccountUseCase countAccountUseCase;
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
	void 같은_토스계좌를_다시_등록하면_기존_계좌를_반환한다() {
		final ObjectId accountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());

		final ObjectId registeredAccountId = manageAccountUseCase.registerTossBrokerage(
			ManageAccountCommand.RegisterTossBrokerage.builder()
				.customerId(CUSTOMER_ID)
				.accountNumber(ACCOUNT_NUMBER)
				.accountSequence(1)
				.accountName("실제 계좌")
				.registeredAmount(BigDecimal.valueOf(2_000_000))
				.currency(Currency.KRW)
				.build());

		assertThat(registeredAccountId).isEqualTo(accountId);
		assertThat(accountRepository.count()).isEqualTo(1);
		assertThat(countAccountUseCase.countBrokerageAccounts(CUSTOMER_ID)).isEqualTo(1);
		assertThat(findAccountUseCase.findAccount(accountId).registeredAmount()).isEqualByComparingTo("2000000");
	}

	@Test
	void 가상계좌는_항상_0원으로_등록한다() {
		final ObjectId brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());

		final ObjectId virtualAccountId = manageAccountUseCase.registerVirtual(virtualCommand(brokerageAccountId));

		assertThat(findAccountUseCase.findAccount(virtualAccountId).registeredAmount()).isZero();
	}

	@Test
	void 같은_실제계좌_계층_안에서_금액을_이체한다() {
		final ObjectId brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final ObjectId firstVirtualAccountId = manageAccountUseCase.registerVirtual(
			virtualCommand(brokerageAccountId, "01", "첫 번째 계좌"));
		final ObjectId secondVirtualAccountId = manageAccountUseCase.registerVirtual(
			virtualCommand(brokerageAccountId, "01", "두 번째 계좌"));

		transfer(brokerageAccountId, firstVirtualAccountId, BigDecimal.valueOf(300_000));
		transfer(firstVirtualAccountId, secondVirtualAccountId, BigDecimal.valueOf(100_000));
		transfer(secondVirtualAccountId, brokerageAccountId, BigDecimal.valueOf(50_000));

		assertThat(findAccountUseCase.findAccount(brokerageAccountId).registeredAmount())
			.isEqualByComparingTo("750000");
		assertThat(findAccountUseCase.findAccount(firstVirtualAccountId).registeredAmount())
			.isEqualByComparingTo("200000");
		assertThat(findAccountUseCase.findAccount(secondVirtualAccountId).registeredAmount())
			.isEqualByComparingTo("50000");
	}

	@Test
	void 다른_실제계좌_계층으로는_이체하지_않는다() {
		final ObjectId sourceAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final ObjectId targetAccountId = manageAccountUseCase.registerTossBrokerage(
			ManageAccountCommand.RegisterTossBrokerage.builder()
				.customerId(CUSTOMER_ID)
				.accountNumber("09876543210987654321")
				.accountSequence(2)
				.accountName("다른 계좌")
				.registeredAmount(BigDecimal.valueOf(1_000_000))
				.currency(Currency.KRW)
				.build());

		assertThatThrownBy(() -> transfer(sourceAccountId, targetAccountId, BigDecimal.ONE))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.TRANSFER_ACCOUNT_HIERARCHY_INVALID.getCode());
	}

	@Test
	void 잔액을_초과하거나_0원_이하를_이체하지_않는다() {
		final ObjectId brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final ObjectId virtualAccountId = manageAccountUseCase.registerVirtual(virtualCommand(brokerageAccountId));

		assertThatThrownBy(() -> transfer(brokerageAccountId, virtualAccountId, BigDecimal.ZERO))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.TRANSFER_AMOUNT_INVALID.getCode());
		assertThatThrownBy(() -> transfer(virtualAccountId, brokerageAccountId, BigDecimal.ONE))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.TRANSFER_BALANCE_INSUFFICIENT.getCode());
		assertThatThrownBy(() -> transfer(brokerageAccountId, brokerageAccountId, BigDecimal.ONE))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.TRANSFER_ACCOUNT_SAME.getCode());
		assertThatThrownBy(() -> transfer(brokerageAccountId, UNKNOWN_ACCOUNT_ID, BigDecimal.ONE))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.ACCOUNT_NOT_FOUND.getCode());
	}

	@Test
	void 통화가_다른_가상계좌로는_이체하지_않는다() {
		final ObjectId brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final ObjectId virtualAccountId = manageAccountUseCase.registerVirtual(virtualCommand(brokerageAccountId));
		entityManager.flush();
		jdbcTemplate.update("UPDATE ACCT.virtual_account SET currency = 'USD' WHERE account_id = ?",
			virtualAccountId.value());
		entityManager.clear();

		assertThatThrownBy(() -> transfer(brokerageAccountId, virtualAccountId, BigDecimal.ONE))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.TRANSFER_CURRENCY_MISMATCH.getCode());
	}

	@Test
	void 활성_고객의_가상계좌를_수정한다() {
		final ObjectId brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final ObjectId accountId = manageAccountUseCase.registerVirtual(virtualCommand(brokerageAccountId));

		manageAccountUseCase.updateVirtual(ManageAccountCommand.UpdateVirtual.builder()
			.customerId(CUSTOMER_ID)
			.accountId(accountId)
			.accountName("수정 계좌")
			.build());
		entityManager.flush();
		entityManager.clear();

		final AccountResult result = findAccountUseCase.findAccount(CUSTOMER_ID, accountId);
		assertThat(result.accountName()).isEqualTo("수정 계좌");
		assertThat(result.registeredAmount()).isZero();
		assertThat(result.currency()).isEqualTo(Currency.KRW);
	}

	@Test
	void 다른_고객의_가상계좌는_수정하거나_제거하지_않는다() {
		final ObjectId brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final ObjectId accountId = manageAccountUseCase.registerVirtual(virtualCommand(brokerageAccountId));

		assertThatThrownBy(() -> manageAccountUseCase.updateVirtual(ManageAccountCommand.UpdateVirtual.builder()
			.customerId(OTHER_CUSTOMER_ID)
			.accountId(accountId)
			.accountName("수정 계좌")
			.build()))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.ACCOUNT_NOT_FOUND.getCode());
		assertThatThrownBy(() -> manageAccountUseCase.deleteVirtual(ManageAccountCommand.DeleteVirtual.builder()
			.customerId(OTHER_CUSTOMER_ID)
			.accountId(accountId)
			.build()))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.ACCOUNT_NOT_FOUND.getCode());
	}

	@Test
	void 가상계좌를_제거하면_해당_가상계좌의_자산이력만_함께_제거한다() {
		final ObjectId brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final ObjectId virtualAccountId = manageAccountUseCase.registerVirtual(virtualCommand(brokerageAccountId));
		final ObjectId remainingVirtualAccountId = manageAccountUseCase.registerVirtual(
			virtualCommand(brokerageAccountId, "02", "유지 계좌"));
		manageAccountUseCase.saveHolding(ManageAccountCommand.SaveHolding.builder()
			.accountId(virtualAccountId)
			.market(Market.KOSPI)
			.symbol("005930")
			.quantity(BigDecimal.ONE)
			.averagePrice(BigDecimal.valueOf(70000))
			.currency(Currency.KRW)
			.build());
		manageAccountUseCase.recordTransaction(ManageAccountCommand.RecordTransaction.builder()
			.transactionId(TRANSACTION_ID)
			.accountId(virtualAccountId)
			.transactionType("DEPOSIT")
			.amount(BigDecimal.ONE)
			.currency(Currency.KRW)
			.transactedAt(Instant.parse("2026-08-13T01:00:00Z"))
			.build());

		manageAccountUseCase.deleteVirtual(ManageAccountCommand.DeleteVirtual.builder()
			.customerId(CUSTOMER_ID)
			.accountId(virtualAccountId)
			.build());
		entityManager.flush();
		entityManager.clear();

		assertThat(countAccountUseCase.countBrokerageAccounts(CUSTOMER_ID)).isEqualTo(1);
		assertThat(findAccountUseCase.findAccount(CUSTOMER_ID, brokerageAccountId).virtualAccounts())
			.extracting(AccountResult.VirtualAccount::accountId)
			.containsExactly(remainingVirtualAccountId);
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ACCT.account_holding", Long.class)).isZero();
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ACCT.account_transaction", Long.class)).isZero();
	}

	@Test
	void 실제계좌와_가상계좌를_구분하고_가상계좌_거래에_가상계좌_자신의_번호를_저장한다() {
		final ObjectId brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final ObjectId virtualAccountId = manageAccountUseCase.registerVirtual(virtualCommand(brokerageAccountId));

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
			.transactionId(ObjectId.of("ACCT-TRNS-20260813010000-eeeeeeeeeee"))
			.accountId(brokerageAccountId)
			.brokerTransactionId("toss-transaction-2")
			.transactionType("DEPOSIT")
			.amount(BigDecimal.valueOf(100_000))
			.currency(Currency.KRW)
			.transactedAt(Instant.parse("2026-08-13T01:00:00Z"))
			.build());

		final Map<String, Object> brokerageAccount = jdbcTemplate.queryForMap(
			"SELECT broker, account_number FROM ACCT.account WHERE account_id = ?",
			brokerageAccountId.value());
		assertThat(brokerageAccount).containsEntry("BROKER", "TOSS");
		assertThat(brokerageAccount.get("ACCOUNT_NUMBER")).asString().doesNotContain(ACCOUNT_NUMBER);
		assertThat(jdbcTemplate.queryForObject(
			"SELECT account_sequence FROM ACCT.toss_brokerage_account WHERE account_id = ?",
			Integer.class, brokerageAccountId.value())).isEqualTo(1);
		final Map<String, Object> virtualAccount = jdbcTemplate.queryForMap(
			"SELECT brokerage_account_id, account_number FROM ACCT.virtual_account WHERE account_id = ?",
			virtualAccountId.value());
		assertThat(virtualAccount).containsEntry("BROKERAGE_ACCOUNT_ID", brokerageAccountId.value());
		assertThat(virtualAccount.get("ACCOUNT_NUMBER")).asString()
			.matches("271-01-[0-9ACDEFHJKMNPRTUVWXY]{8}-\\d");
		assertThat(jdbcTemplate.queryForMap(
			"SELECT market, symbol FROM ACCT.account_holding WHERE account_id = ?",
			virtualAccountId.value()))
			.containsEntry("MARKET", "KOSPI")
			.containsEntry("SYMBOL", "005930");
		final Map<String, Object> transaction = jdbcTemplate.queryForMap(
			"SELECT account_number, market, symbol FROM ACCT.account_transaction WHERE transaction_id = ?",
			TRANSACTION_ID.value());
		assertThat(transaction)
			.containsEntry("MARKET", "KOSPI")
			.containsEntry("SYMBOL", "005930");
		assertThat(transaction.get("ACCOUNT_NUMBER")).asString()
			.isNotEqualTo(virtualAccount.get("ACCOUNT_NUMBER"));

		entityManager.clear();
		assertThat(accountRepository.findById(brokerageAccountId.value()))
			.get()
			.extracting("accountNumber")
			.isEqualTo(ACCOUNT_NUMBER);
		assertThat(transactionRepository.findById(TRANSACTION_ID.value()))
			.get()
			.extracting("accountNumber")
			.isEqualTo(virtualAccount.get("ACCOUNT_NUMBER").toString());
	}

	@Test
	void 일반_증권사_실제계좌를_등록한다() {
		final ObjectId accountId = manageAccountUseCase.registerBrokerage(
			ManageAccountCommand.RegisterBrokerage.builder()
				.customerId(CUSTOMER_ID)
				.broker("KIWOOM")
				.accountNumber(ACCOUNT_NUMBER)
				.accountName("키움 계좌")
				.registeredAmount(BigDecimal.valueOf(1_000_000))
				.currency(Currency.KRW)
				.build());

		final Map<String, Object> account = jdbcTemplate.queryForMap(
			"SELECT broker, account_number FROM ACCT.account WHERE account_id = ?",
			accountId.value());
		assertThat(account).containsEntry("BROKER", "KIWOOM");
		assertThat(account.get("ACCOUNT_NUMBER")).asString().doesNotContain(ACCOUNT_NUMBER);
	}

	@Test
	void 고객별로_자신의_실제계좌만_조회한다() {
		final ObjectId accountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final ObjectId otherAccountId = manageAccountUseCase.registerTossBrokerage(
			ManageAccountCommand.RegisterTossBrokerage.builder()
				.customerId(OTHER_CUSTOMER_ID)
				.accountNumber("09876543210987654321")
				.accountSequence(2)
				.accountName("다른 고객 계좌")
				.registeredAmount(BigDecimal.ZERO)
				.currency(Currency.KRW)
				.build());

		assertThat(findAccountUseCase.findAccounts(CUSTOMER_ID))
			.extracting(AccountResult::accountId)
			.containsExactly(accountId);
		assertThat(findAccountUseCase.findAccount(CUSTOMER_ID, accountId).accountId()).isEqualTo(accountId);
		assertThatThrownBy(() -> findAccountUseCase.findAccount(CUSTOMER_ID, otherAccountId))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.ACCOUNT_NOT_FOUND.getCode());
		assertThat(countAccountUseCase.countBrokerageAccounts(CUSTOMER_ID)).isEqualTo(1);
	}

	@Test
	void 가상계좌를_다른_가상계좌에_연결하지_않는다() {
		final ObjectId brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final ObjectId virtualAccountId = manageAccountUseCase.registerVirtual(virtualCommand(brokerageAccountId));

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
	void 다른_고객의_실제계좌로_가상계좌를_만들지_않는다() {
		final ObjectId otherAccountId = manageAccountUseCase.registerTossBrokerage(
			ManageAccountCommand.RegisterTossBrokerage.builder()
				.customerId(OTHER_CUSTOMER_ID)
				.accountNumber("09876543210987654321")
				.accountSequence(2)
				.accountName("다른 고객 계좌")
				.registeredAmount(BigDecimal.ZERO)
				.currency(Currency.KRW)
				.build());

		assertThatThrownBy(() -> manageAccountUseCase.registerVirtual(virtualCommand(otherAccountId)))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.ACCOUNT_NOT_FOUND.getCode());
	}

	@Test
	void 가상계좌_번호가_20자를_초과하면_등록하지_않는다() {
		final ObjectId brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());

		assertThatThrownBy(() -> manageAccountUseCase.registerVirtual(
			virtualCommand(brokerageAccountId, "001", "전략 계좌")))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_SUBJECT_CODE_INVALID.getCode());
	}

	@Test
	void 지원하지_않는_증권사에는_가상계좌를_등록하지_않는다() {
		final ObjectId brokerageAccountId = manageAccountUseCase.registerBrokerage(
			ManageAccountCommand.RegisterBrokerage.builder()
				.customerId(CUSTOMER_ID)
				.broker("UNKNOWN")
				.accountNumber("1234567890")
				.accountName("미지원 계좌")
				.registeredAmount(BigDecimal.ZERO)
				.currency(Currency.KRW)
				.build());

		assertThatThrownBy(() -> manageAccountUseCase.registerVirtual(virtualCommand(brokerageAccountId)))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_INSTITUTION_CODE_INVALID.getCode());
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

	@Test
	void 계좌를_조회하면_가상계좌와_보유종목을_함께_반환한다() {
		final ObjectId brokerageAccountId = manageAccountUseCase.registerTossBrokerage(tossBrokerageCommand());
		final ObjectId virtualAccountId = manageAccountUseCase.registerVirtual(virtualCommand(brokerageAccountId));
		manageAccountUseCase.saveHolding(ManageAccountCommand.SaveHolding.builder()
			.accountId(virtualAccountId)
			.market(Market.KOSPI)
			.symbol("005930")
			.quantity(BigDecimal.TEN)
			.averagePrice(BigDecimal.valueOf(70000))
			.currency(Currency.KRW)
			.build());
		entityManager.flush();
		entityManager.clear();

		final AccountResult result = findAccountUseCase.findAccount(brokerageAccountId);

		assertThat(result.accountId()).isEqualTo(brokerageAccountId);
		assertThat(result.broker()).isEqualTo("TOSS");
		assertThat(result.accountNumber()).isEqualTo(ACCOUNT_NUMBER);
		assertThat(result.virtualAccounts())
			.extracting(AccountResult.VirtualAccount::accountId)
			.containsExactly(virtualAccountId);
		assertThat(result.holdings()).isEmpty();

		final AccountResult virtualResult = findAccountUseCase.findAccount(virtualAccountId);
		assertThat(virtualResult.accountId()).isEqualTo(virtualAccountId);
		assertThat(virtualResult.holdings())
			.extracting(AccountResult.Holding::market, AccountResult.Holding::symbol)
			.containsExactly(tuple(Market.KOSPI, "005930"));
	}

	@Test
	void 존재하지_않는_계좌를_조회하면_예외가_발생한다() {
		assertThatThrownBy(() -> findAccountUseCase.findAccount(UNKNOWN_ACCOUNT_ID))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.ACCOUNT_NOT_FOUND.getCode());
	}

	private ManageAccountCommand.RegisterTossBrokerage tossBrokerageCommand() {
		return ManageAccountCommand.RegisterTossBrokerage.builder()
			.customerId(CUSTOMER_ID)
			.accountNumber(ACCOUNT_NUMBER)
			.accountSequence(1)
			.accountName("실제 계좌")
			.registeredAmount(BigDecimal.valueOf(1_000_000))
			.currency(Currency.KRW)
			.build();
	}

	private ManageAccountCommand.RegisterVirtual virtualCommand(final ObjectId brokerageAccountId) {
		return virtualCommand(brokerageAccountId, "01", "전략 계좌");
	}

	private ManageAccountCommand.RegisterVirtual virtualCommand(
		final ObjectId brokerageAccountId,
		final String subjectCode,
		final String accountName
	) {
		return ManageAccountCommand.RegisterVirtual.builder()
			.customerId(CUSTOMER_ID)
			.brokerageAccountId(brokerageAccountId)
			.subjectCode(subjectCode)
			.accountName(accountName)
			.build();
	}

	private void transfer(final ObjectId sourceAccountId, final ObjectId targetAccountId, final BigDecimal amount) {
		manageAccountUseCase.transfer(ManageAccountCommand.Transfer.builder()
			.customerId(CUSTOMER_ID)
			.sourceAccountId(sourceAccountId)
			.targetAccountId(targetAccountId)
			.amount(amount)
			.build());
	}
}
