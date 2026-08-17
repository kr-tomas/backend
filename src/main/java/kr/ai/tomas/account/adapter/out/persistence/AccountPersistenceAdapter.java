package kr.ai.tomas.account.adapter.out.persistence;

import static kr.ai.tomas.account.domain.exception.AccountErrorCode.*;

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
import kr.ai.tomas.account.domain.exception.AccountException;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.persistence.ObjectIdGenerator;
import kr.ai.tomas.common.persistence.TimestampMode;
import lombok.RequiredArgsConstructor;

/** 실제 증권사 계좌와 가상 계좌의 자산 이력을 ACCT 스키마에 저장합니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class AccountPersistenceAdapter implements AccountPort {
	private static final String SERVICE_CODE = "ACCT";
	private static final String BROKERAGE_ACCOUNT_CATEGORY_CODE = "ACNT";
	private static final String VIRTUAL_ACCOUNT_CATEGORY_CODE = "VACT";

	private final ObjectIdGenerator objectIdGenerator;
	private final AccountJpaRepository accountRepository;
	private final VirtualAccountJpaRepository virtualAccountRepository;
	private final AccountHoldingJpaRepository holdingRepository;
	private final AccountTransactionJpaRepository transactionRepository;
	private final TossBrokerageAccountJpaRepository tossAccountRepository;

	@Override
	public ObjectId registerBrokerage(final ManageAccountCommand.RegisterBrokerage command) {
		final ObjectId accountId = objectIdGenerator.generate(
			SERVICE_CODE, BROKERAGE_ACCOUNT_CATEGORY_CODE, TimestampMode.VISIBLE);
		accountRepository.saveAndFlush(AccountEntity.builder()
			.accountId(accountId)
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
		final ObjectId accountId = objectIdGenerator.generate(
			SERVICE_CODE, BROKERAGE_ACCOUNT_CATEGORY_CODE, TimestampMode.VISIBLE);
		accountRepository.saveAndFlush(AccountEntity.builder()
			.accountId(accountId)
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
		final AccountEntity brokerageAccount = accountRepository
			.findById(command.brokerageAccountId().value())
			.orElseThrow(() -> new AccountException(ACCOUNT_NOT_FOUND));
		final ObjectId accountId = objectIdGenerator.generate(
			SERVICE_CODE, VIRTUAL_ACCOUNT_CATEGORY_CODE, TimestampMode.VISIBLE);
		virtualAccountRepository.save(VirtualAccountEntity.builder()
			.accountId(accountId)
			.account(brokerageAccount)
			.accountNumber(command.accountNumber())
			.accountName(command.accountName())
			.registeredAmount(command.registeredAmount())
			.currency(command.currency())
			.build());
		return accountId;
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

	private void requireAccountExists(final ObjectId accountId) {
		final String accountIdValue = accountId.value();
		if (accountRepository.existsById(accountIdValue)
			|| virtualAccountRepository.existsById(accountIdValue)) {
			return;
		}
		throw new AccountException(ACCOUNT_NOT_FOUND);
	}
}
