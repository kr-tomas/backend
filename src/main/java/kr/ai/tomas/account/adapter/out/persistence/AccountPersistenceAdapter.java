package kr.ai.tomas.account.adapter.out.persistence;

import static kr.ai.tomas.account.domain.exception.AccountErrorCode.*;

import java.math.BigDecimal;
import java.util.List;

import kr.ai.tomas.account.adapter.out.persistence.entity.AccountEntity;
import kr.ai.tomas.account.adapter.out.persistence.entity.AccountHoldingEntity;
import kr.ai.tomas.account.adapter.out.persistence.entity.AccountHoldingId;
import kr.ai.tomas.account.adapter.out.persistence.entity.AccountTransactionEntity;
import kr.ai.tomas.account.adapter.out.persistence.entity.TossBrokerageAccountEntity;
import kr.ai.tomas.account.adapter.out.persistence.entity.VirtualAccountEntity;
import kr.ai.tomas.account.adapter.out.persistence.repository.AccountHoldingJpaRepository;
import kr.ai.tomas.account.adapter.out.persistence.repository.AccountJpaRepository;
import kr.ai.tomas.account.adapter.out.persistence.repository.AccountTransactionJpaRepository;
import kr.ai.tomas.account.adapter.out.persistence.repository.TossBrokerageAccountJpaRepository;
import kr.ai.tomas.account.adapter.out.persistence.repository.VirtualAccountJpaRepository;
import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.account.application.port.out.AccountPort;
import kr.ai.tomas.account.application.result.AccountResult;
import kr.ai.tomas.account.domain.exception.AccountException;
import kr.ai.tomas.account.domain.type.AccountObjectIdCode;
import kr.ai.tomas.account.domain.type.InstitutionCode;
import kr.ai.tomas.account.domain.virtualaccount.VirtualAccountNumberGenerator;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.persistence.ObjectIdGenerator;
import kr.ai.tomas.common.persistence.TimestampMode;
import lombok.RequiredArgsConstructor;

/** 실제 증권사 계좌와 가상 계좌의 자산 이력을 ACCT 스키마에 저장합니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class AccountPersistenceAdapter implements AccountPort {
	private final ObjectIdGenerator objectIdGenerator;
	private final AccountJpaRepository accountRepository;
	private final VirtualAccountJpaRepository virtualAccountRepository;
	private final AccountHoldingJpaRepository holdingRepository;
	private final AccountTransactionJpaRepository transactionRepository;
	private final TossBrokerageAccountJpaRepository tossAccountRepository;

	@Override
	public ObjectId registerBrokerage(final ManageAccountCommand.RegisterBrokerage command) {
		final ObjectId accountId = objectIdGenerator.generate(
			AccountObjectIdCode.BROKERAGE_ACCOUNT, TimestampMode.VISIBLE);
		accountRepository.saveAndFlush(AccountEntity.builder()
			.accountId(accountId)
			.customerId(command.customerId())
			.broker(command.broker())
			.accountNumber(command.accountNumber())
			.accountName(command.accountName())
			.registeredAmount(command.registeredAmount())
			.currency(command.currency())
			.build());
		return accountId;
	}

	@Override
	public ObjectId registerTossBrokerage(final ManageAccountCommand.RegisterTossBrokerage command) {
		final var registeredAccount = accountRepository.findByCustomerIdAndBrokerAndAccountNumber(
			command.customerId().value(), "TOSS", command.accountNumber());
		if (registeredAccount.isPresent()) {
			final AccountEntity account = registeredAccount.get();
			account.updateBalance(command.registeredAmount(), command.currency());
			accountRepository.saveAndFlush(account);
			return ObjectId.of(account.getAccountId());
		}
		final ObjectId accountId = objectIdGenerator.generate(
			AccountObjectIdCode.BROKERAGE_ACCOUNT, TimestampMode.VISIBLE);
		accountRepository.saveAndFlush(AccountEntity.builder()
			.accountId(accountId)
			.customerId(command.customerId())
			.broker("TOSS")
			.accountNumber(command.accountNumber())
			.accountName(command.accountName())
			.registeredAmount(command.registeredAmount())
			.currency(command.currency())
			.build());
		tossAccountRepository.save(new TossBrokerageAccountEntity(accountId.value(), command.accountSequence()));
		return accountId;
	}

	@Override
	public ObjectId registerVirtual(final ManageAccountCommand.RegisterVirtual command) {
		final AccountEntity brokerageAccount = findOwnedBrokerage(command.customerId(), command.brokerageAccountId());
		final InstitutionCode institutionCode;
		try {
			institutionCode = InstitutionCode.fromBroker(brokerageAccount.getBroker());
		} catch (final IllegalArgumentException exception) {
			throw new AccountException(VIRTUAL_ACCOUNT_INSTITUTION_CODE_INVALID);
		}
		final ObjectId accountId = objectIdGenerator.generate(
			AccountObjectIdCode.VIRTUAL_ACCOUNT, TimestampMode.VISIBLE);
		virtualAccountRepository.save(VirtualAccountEntity.builder()
			.accountId(accountId)
			.account(brokerageAccount)
			.accountNumber(VirtualAccountNumberGenerator.generate(institutionCode, command.subjectCode()))
			.accountName(command.accountName())
			.registeredAmount(BigDecimal.ZERO)
			.currency(brokerageAccount.getCurrency())
			.build());
		return accountId;
	}

	@Override
	public void updateVirtual(final ManageAccountCommand.UpdateVirtual command) {
		final VirtualAccountEntity account = findOwnedVirtual(command.customerId(), command.accountId());
		account.update(command.accountName());
		virtualAccountRepository.saveAndFlush(account);
	}

	@Override
	public void deleteVirtual(final ManageAccountCommand.DeleteVirtual command) {
		final VirtualAccountEntity account = findOwnedVirtual(command.customerId(), command.accountId());
		deleteAccountHistory(account.getAccountId());
		virtualAccountRepository.delete(account);
	}

	@Override
	public void transfer(final ManageAccountCommand.Transfer command) {
		if (command.sourceAccountId().equals(command.targetAccountId())) {
			throw new AccountException(TRANSFER_ACCOUNT_SAME);
		}
		if (command.amount() == null || command.amount().signum() <= 0) {
			throw new AccountException(TRANSFER_AMOUNT_INVALID);
		}
		final OwnedAccount source = findOwnedAccount(command.customerId(), command.sourceAccountId());
		final OwnedAccount target = findOwnedAccount(command.customerId(), command.targetAccountId());
		if (!source.brokerageAccountId().equals(target.brokerageAccountId())) {
			throw new AccountException(TRANSFER_ACCOUNT_HIERARCHY_INVALID);
		}
		if (source.currency() != target.currency()) {
			throw new AccountException(TRANSFER_CURRENCY_MISMATCH);
		}
		if (source.balance().compareTo(command.amount()) < 0) {
			throw new AccountException(TRANSFER_BALANCE_INSUFFICIENT);
		}
		source.withdraw(command.amount());
		target.deposit(command.amount());
	}

	@Override
	public void saveHolding(final ManageAccountCommand.SaveHolding command) {
		requireAccountExists(command.accountId());
		final AccountHoldingId holdingId = new AccountHoldingId(
			command.accountId().value(), command.market(), command.symbol());
		final AccountHoldingEntity holding = holdingRepository.findById(holdingId)
			.orElseGet(() -> AccountHoldingEntity.builder()
				.accountId(command.accountId())
				.market(command.market())
				.symbol(command.symbol())
				.quantity(command.quantity())
				.averagePrice(command.averagePrice())
				.currency(command.currency())
				.build());
		holding.update(command.quantity(), command.averagePrice(), command.currency());
		holdingRepository.saveAndFlush(holding);
	}

	@Override
	public void recordTransaction(final ManageAccountCommand.RecordTransaction command) {
		final String accountIdValue = command.accountId().value();
		final String accountNumber = accountRepository.findById(accountIdValue)
			.map(AccountEntity::getAccountNumber)
			.or(() -> virtualAccountRepository.findById(accountIdValue)
				.map(VirtualAccountEntity::getAccountNumber))
			.orElseThrow(() -> new AccountException(ACCOUNT_NOT_FOUND));
		transactionRepository.saveAndFlush(AccountTransactionEntity.builder()
			.transactionId(command.transactionId())
			.accountId(command.accountId())
			.accountNumber(accountNumber)
			.brokerTransactionId(command.brokerTransactionId())
			.transactionType(command.transactionType())
			.market(command.market())
			.symbol(command.symbol())
			.quantity(command.quantity())
			.unitPrice(command.unitPrice())
			.amount(command.amount())
			.currency(command.currency())
			.transactedAt(command.transactedAt())
			.build());
	}

	@Override
	public AccountResult findAccount(final ObjectId accountId) {
		return accountRepository.findById(accountId.value())
			.map(this::toResult)
			.or(() -> virtualAccountRepository.findById(accountId.value()).map(this::toResult))
			.orElseThrow(() -> new AccountException(ACCOUNT_NOT_FOUND));
	}

	@Override
	public AccountResult findAccount(final ObjectId customerId, final ObjectId accountId) {
		return accountRepository.findByAccountIdAndCustomerId(accountId.value(), customerId.value())
			.map(this::toResult)
			.or(() -> virtualAccountRepository.findByAccountIdAndAccountCustomerId(
				accountId.value(), customerId.value()).map(this::toResult))
			.orElseThrow(() -> new AccountException(ACCOUNT_NOT_FOUND));
	}

	@Override
	public List<AccountResult> findAccounts(final ObjectId customerId) {
		return accountRepository.findByCustomerIdOrderByCreatedAtAsc(customerId.value()).stream()
			.map(this::toResult)
			.toList();
	}

	@Override
	public long countBrokerageAccounts(final ObjectId customerId) {
		return accountRepository.countByCustomerId(customerId.value());
	}

	private AccountResult toResult(final AccountEntity account) {
		return AccountResult.builder()
			.accountId(ObjectId.of(account.getAccountId()))
			.broker(account.getBroker())
			.accountNumber(account.getAccountNumber())
			.accountName(account.getAccountName())
			.accountSequence(findAccountSequence(account.getAccountId()))
			.registeredAmount(account.getRegisteredAmount())
			.currency(account.getCurrency())
			.virtualAccounts(account.getVirtualAccounts().stream()
				.map(virtualAccount -> AccountResult.VirtualAccount.builder()
					.accountId(ObjectId.of(virtualAccount.getAccountId()))
					.accountNumber(virtualAccount.getAccountNumber())
					.accountName(virtualAccount.getAccountName())
					.registeredAmount(virtualAccount.getRegisteredAmount())
					.currency(virtualAccount.getCurrency())
					.build())
				.toList())
			.holdings(toHoldings(account.getAccountId()))
			.build();
	}

	private AccountResult toResult(final VirtualAccountEntity virtualAccount) {
		return AccountResult.builder()
			.accountId(ObjectId.of(virtualAccount.getAccountId()))
			.broker(virtualAccount.getAccount().getBroker())
			.accountNumber(virtualAccount.getAccountNumber())
			.accountName(virtualAccount.getAccountName())
			.accountSequence(findAccountSequence(virtualAccount.getAccount().getAccountId()))
			.registeredAmount(virtualAccount.getRegisteredAmount())
			.currency(virtualAccount.getCurrency())
			.virtualAccounts(List.of())
			.holdings(toHoldings(virtualAccount.getAccountId()))
			.build();
	}

	/** 토스증권 계좌 일련번호를 조회하고, 토스증권 계좌가 아니면 null을 반환합니다. */
	private Integer findAccountSequence(final String accountId) {
		return tossAccountRepository.findById(accountId)
			.map(TossBrokerageAccountEntity::getAccountSequence)
			.orElse(null);
	}

	private List<AccountResult.Holding> toHoldings(final String accountId) {
		return holdingRepository.findByIdAccountId(accountId).stream()
			.map(holding -> AccountResult.Holding.builder()
				.market(holding.getId().market())
				.symbol(holding.getId().symbol())
				.quantity(holding.getQuantity())
				.averagePrice(holding.getAveragePrice())
				.currency(holding.getCurrency())
				.build())
			.toList();
	}

	private void requireAccountExists(final ObjectId accountId) {
		final String accountIdValue = accountId.value();
		if (accountRepository.existsById(accountIdValue)
			|| virtualAccountRepository.existsById(accountIdValue)) {
			return;
		}
		throw new AccountException(ACCOUNT_NOT_FOUND);
	}

	private AccountEntity findOwnedBrokerage(final ObjectId customerId, final ObjectId accountId) {
		return accountRepository.findByAccountIdAndCustomerId(accountId.value(), customerId.value())
			.orElseThrow(() -> new AccountException(ACCOUNT_NOT_FOUND));
	}

	private VirtualAccountEntity findOwnedVirtual(final ObjectId customerId, final ObjectId accountId) {
		return virtualAccountRepository.findByAccountIdAndAccountCustomerId(
				accountId.value(), customerId.value())
			.orElseThrow(() -> new AccountException(ACCOUNT_NOT_FOUND));
	}

	private OwnedAccount findOwnedAccount(final ObjectId customerId, final ObjectId accountId) {
		return accountRepository.findByAccountIdAndCustomerId(accountId.value(), customerId.value())
			.map(account -> new OwnedAccount(account, null))
			.or(() -> virtualAccountRepository.findByAccountIdAndAccountCustomerId(
				accountId.value(), customerId.value()).map(account -> new OwnedAccount(account.getAccount(), account)))
			.orElseThrow(() -> new AccountException(ACCOUNT_NOT_FOUND));
	}

	private void deleteAccountHistory(final String accountId) {
		holdingRepository.deleteByIdAccountId(accountId);
		transactionRepository.deleteByAccountId(accountId);
	}

	private record OwnedAccount(AccountEntity brokerageAccount, VirtualAccountEntity virtualAccount) {
		private String brokerageAccountId() {
			return brokerageAccount.getAccountId();
		}

		private BigDecimal balance() {
			return virtualAccount == null ? brokerageAccount.getRegisteredAmount() :
				virtualAccount.getRegisteredAmount();
		}

		private Currency currency() {
			return virtualAccount == null ? brokerageAccount.getCurrency() : virtualAccount.getCurrency();
		}

		private void withdraw(final BigDecimal amount) {
			if (virtualAccount == null) {
				brokerageAccount.withdraw(amount);
			} else {
				virtualAccount.withdraw(amount);
			}
		}

		private void deposit(final BigDecimal amount) {
			if (virtualAccount == null) {
				brokerageAccount.deposit(amount);
			} else {
				virtualAccount.deposit(amount);
			}
		}
	}
}
