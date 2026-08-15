package kr.ai.tomas.account.adapter.out.persistence.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import kr.ai.tomas.account.domain.type.AccountType;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.CompactUuid;
import kr.ai.tomas.common.persistence.SearchableEncryptedStringConverter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 실제 증권사 계좌 또는 그 하위 가상 계좌 Entity입니다. */
@Getter
@Entity
@Table(name = "account", schema = "ACCT")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountEntity extends AuditableEntity {
	@Id
	@Column(name = "account_id", columnDefinition = "CHAR(32)")
	private String accountId;
	@Column(name = "brokerage_account_id", columnDefinition = "CHAR(32)")
	private String brokerageAccountId;
	@Enumerated(EnumType.STRING)
	@Column(name = "account_type", nullable = false, length = 10)
	private AccountType accountType;
	@Column(name = "broker", length = 20)
	private String broker;
	@Column(name = "account_number", length = 512)
	@Convert(converter = SearchableEncryptedStringConverter.class)
	private String accountNumber;
	@Column(name = "account_name", nullable = false, length = 512)
	@Convert(converter = SearchableEncryptedStringConverter.class)
	private String accountName;
	@Column(name = "registered_amount", nullable = false, precision = 20, scale = 4)
	private BigDecimal registeredAmount;
	@Enumerated(EnumType.STRING)
	@Column(name = "currency", nullable = false, length = 3)
	private Currency currency;

	public static AccountEntity brokerage(
		final UUID accountId,
		final String broker,
		final String accountNumber,
		final String accountName,
		final BigDecimal registeredAmount,
		final Currency currency
	) {
		return new AccountEntity(accountId, null, AccountType.BROKERAGE, broker, accountNumber,
			accountName, registeredAmount, currency);
	}

	public static AccountEntity virtual(
		final UUID accountId,
		final UUID brokerageAccountId,
		final String accountName,
		final BigDecimal registeredAmount,
		final Currency currency
	) {
		return new AccountEntity(accountId, brokerageAccountId, AccountType.VIRTUAL, null, null,
			accountName, registeredAmount, currency);
	}

	private AccountEntity(
		final UUID accountId,
		final UUID brokerageAccountId,
		final AccountType accountType,
		final String broker,
		final String accountNumber,
		final String accountName,
		final BigDecimal registeredAmount,
		final Currency currency
	) {
		this.accountId = CompactUuid.compact(accountId);
		this.brokerageAccountId = CompactUuid.compact(brokerageAccountId);
		this.accountType = accountType;
		this.broker = broker;
		this.accountNumber = accountNumber;
		this.accountName = accountName;
		this.registeredAmount = registeredAmount;
		this.currency = currency;
	}
}
