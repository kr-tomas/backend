package kr.ai.tomas.account.adapter.out.persistence.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import kr.ai.tomas.account.domain.exception.AccountErrorCode;
import kr.ai.tomas.account.domain.exception.AccountException;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.ObjectId;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 실제 증권사 계좌 하위의 가상 계좌 Entity입니다. */
@Getter
@Entity
@Table(name = "virtual_account", schema = "ACCT")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VirtualAccountEntity extends AuditableEntity {
	private static final int ACCOUNT_NUMBER_MAX_LENGTH = 20;

	@Id
	@Column(name = "account_id", columnDefinition = "CHAR(36)")
	private String accountId;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "brokerage_account_id", nullable = false)
	private AccountEntity account;
	@Column(name = "account_number", nullable = false, length = 20)
	private String accountNumber;
	@Column(name = "account_name", nullable = false, length = 100)
	private String accountName;
	@Column(name = "registered_amount", nullable = false, precision = 20, scale = 4)
	private BigDecimal registeredAmount;
	@Enumerated(EnumType.STRING)
	@Column(name = "currency", nullable = false, length = 3)
	private Currency currency;

	@Builder
	public VirtualAccountEntity(
		final ObjectId accountId,
		final AccountEntity account,
		final String accountNumber,
		final String accountName,
		final BigDecimal registeredAmount,
		final Currency currency
	) {
		if (accountNumber.length() > ACCOUNT_NUMBER_MAX_LENGTH) {
			throw new AccountException(AccountErrorCode.VIRTUAL_ACCOUNT_NUMBER_TOO_LONG);
		}
		this.accountId = accountId.value();
		this.account = account;
		this.accountNumber = accountNumber;
		this.accountName = accountName;
		this.registeredAmount = registeredAmount;
		this.currency = currency;
	}

	public void update(
		final String accountName
	) {
		this.accountName = accountName;
	}

	public void withdraw(final BigDecimal amount) {
		registeredAmount = registeredAmount.subtract(amount);
	}

	public void deposit(final BigDecimal amount) {
		registeredAmount = registeredAmount.add(amount);
	}
}
