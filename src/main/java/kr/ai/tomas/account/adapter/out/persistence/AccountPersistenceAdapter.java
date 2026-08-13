package kr.ai.tomas.account.adapter.out.persistence;

import static kr.ai.tomas.account.domain.exception.AccountErrorCode.*;

import java.util.UUID;

import kr.ai.tomas.account.adapter.out.persistence.entity.AccountEntity;
import kr.ai.tomas.account.adapter.out.persistence.entity.AccountHoldingEntity;
import kr.ai.tomas.account.adapter.out.persistence.entity.AccountTransactionEntity;
import kr.ai.tomas.account.adapter.out.persistence.entity.TossBrokerageAccountEntity;
import kr.ai.tomas.account.adapter.out.persistence.repository.AccountHoldingJpaRepository;
import kr.ai.tomas.account.adapter.out.persistence.repository.AccountJpaRepository;
import kr.ai.tomas.account.adapter.out.persistence.repository.AccountTransactionJpaRepository;
import kr.ai.tomas.account.adapter.out.persistence.repository.TossBrokerageAccountJpaRepository;
import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.account.application.port.out.AccountPort;
import kr.ai.tomas.account.domain.exception.AccountException;
import kr.ai.tomas.account.domain.type.AccountType;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import lombok.RequiredArgsConstructor;

/** 실제 증권사 계좌와 가상 계좌의 자산 이력을 ACCT 스키마에 저장합니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class AccountPersistenceAdapter implements AccountPort {
	private final AccountJpaRepository accountRepository;
	private final AccountHoldingJpaRepository holdingRepository;
	private final AccountTransactionJpaRepository transactionRepository;
	private final TossBrokerageAccountJpaRepository tossAccountRepository;

	@Override
	public void registerBrokerage(final ManageAccountCommand.RegisterBrokerage command) {
		accountRepository.saveAndFlush(AccountEntity.brokerage(
			command.accountId(),
			command.broker(),
			command.accountNumber(),
			command.accountName(),
			command.registeredAmount(),
			command.currency()
		));
	}

	@Override
	public void registerTossBrokerage(final ManageAccountCommand.RegisterTossBrokerage command) {
		accountRepository.saveAndFlush(AccountEntity.brokerage(
			command.accountId(),
			"TOSS",
			command.accountNumber(),
			command.accountName(),
			command.registeredAmount(),
			command.currency()
		));
		tossAccountRepository.save(new TossBrokerageAccountEntity(
			compact(command.accountId()), command.accountSequence()));
	}

	@Override
	public void registerVirtual(final ManageAccountCommand.RegisterVirtual command) {
		final AccountEntity brokerageAccount = findAccount(command.brokerageAccountId());
		if (brokerageAccount.getAccountType() != AccountType.BROKERAGE) {
			throw new AccountException(BROKERAGE_ACCOUNT_REQUIRED);
		}
		accountRepository.save(AccountEntity.virtual(
			command.accountId(),
			command.brokerageAccountId(),
			command.accountName(),
			command.registeredAmount(),
			command.currency()
		));
	}

	@Override
	public void saveHolding(final ManageAccountCommand.SaveHolding command) {
		findAccount(command.accountId());
		final AccountHoldingEntity holding = holdingRepository
			.findByAccountIdAndMarketAndSymbol(compact(command.accountId()), command.market(), command.symbol())
			.orElseGet(() -> new AccountHoldingEntity(
				UUID.randomUUID(), command.accountId(), command.market(), command.symbol(),
				command.quantity(), command.averagePrice(), command.currency()
			));
		holding.update(command.quantity(), command.averagePrice(), command.currency());
		holdingRepository.saveAndFlush(holding);
	}

	@Override
	public void recordTransaction(final ManageAccountCommand.RecordTransaction command) {
		final AccountEntity account = findAccount(command.accountId());
		final AccountEntity brokerageAccount = account.getAccountType() == AccountType.BROKERAGE
			? account
			: findAccount(UUID.fromString(hyphenate(account.getBrokerageAccountId())));
		transactionRepository.saveAndFlush(new AccountTransactionEntity(
			command.transactionId(), command.accountId(), brokerageAccount.getAccountNumber(),
			command.brokerTransactionId(), command.transactionType(), command.market(), command.symbol(),
			command.quantity(), command.unitPrice(), command.amount(), command.currency(), command.transactedAt()
		));
	}

	private AccountEntity findAccount(final UUID accountId) {
		return accountRepository.findById(compact(accountId))
			.orElseThrow(() -> new AccountException(ACCOUNT_NOT_FOUND));
	}

	private String compact(final UUID id) {
		return id.toString().replace("-", "");
	}

	private String hyphenate(final String id) {
		return "%s-%s-%s-%s-%s".formatted(
			id.substring(0, 8), id.substring(8, 12), id.substring(12, 16), id.substring(16, 20), id.substring(20));
	}
}
