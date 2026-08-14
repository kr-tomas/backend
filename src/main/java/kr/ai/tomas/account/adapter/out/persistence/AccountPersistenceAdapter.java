package kr.ai.tomas.account.adapter.out.persistence;

import static kr.ai.tomas.account.domain.exception.AccountErrorCode.*;

import java.util.UUID;

import kr.ai.tomas.account.adapter.out.persistence.entity.AccountEntity;
import kr.ai.tomas.account.adapter.out.persistence.entity.AccountHoldingEntity;
import kr.ai.tomas.account.adapter.out.persistence.entity.AccountHoldingId;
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
import kr.ai.tomas.common.persistence.CompactUuid;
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
	public UUID registerBrokerage(final ManageAccountCommand.RegisterBrokerage command) {
		final UUID accountId = UUID.randomUUID();
		accountRepository.saveAndFlush(AccountEntity.brokerage(
			accountId,
			command.broker(),
			command.accountNumber(),
			command.accountName(),
			command.registeredAmount(),
			command.currency()
		));
		return accountId;
	}

	@Override
	public UUID registerTossBrokerage(final ManageAccountCommand.RegisterTossBrokerage command) {
		final UUID accountId = UUID.randomUUID();
		accountRepository.saveAndFlush(AccountEntity.brokerage(
			accountId,
			"TOSS",
			command.accountNumber(),
			command.accountName(),
			command.registeredAmount(),
			command.currency()
		));
		tossAccountRepository.save(new TossBrokerageAccountEntity(
			CompactUuid.compact(accountId), command.accountSequence()));
		return accountId;
	}

	@Override
	public UUID registerVirtual(final ManageAccountCommand.RegisterVirtual command) {
		final AccountEntity brokerageAccount = findAccount(command.brokerageAccountId());
		if (brokerageAccount.getAccountType() != AccountType.BROKERAGE) {
			throw new AccountException(BROKERAGE_ACCOUNT_REQUIRED);
		}
		final UUID accountId = UUID.randomUUID();
		accountRepository.save(AccountEntity.virtual(
			accountId,
			command.brokerageAccountId(),
			command.accountName(),
			command.registeredAmount(),
			command.currency()
		));
		return accountId;
	}

	@Override
	public void saveHolding(final ManageAccountCommand.SaveHolding command) {
		findAccount(command.accountId());
		final AccountHoldingId holdingId = new AccountHoldingId(
			CompactUuid.compact(command.accountId()), command.market(), command.symbol());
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
		final AccountEntity account = findAccount(command.accountId());
		final AccountEntity brokerageAccount = account.getAccountType() == AccountType.BROKERAGE
			? account
			: findAccount(CompactUuid.hyphenate(account.getBrokerageAccountId()));
		transactionRepository.saveAndFlush(AccountTransactionEntity.builder()
			.transactionId(command.transactionId())
			.accountId(command.accountId())
			.accountNumber(brokerageAccount.getAccountNumber())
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

	private AccountEntity findAccount(final UUID accountId) {
		return accountRepository.findById(CompactUuid.compact(accountId))
			.orElseThrow(() -> new AccountException(ACCOUNT_NOT_FOUND));
	}
}
