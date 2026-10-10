package kr.ai.tomas.account.adapter.out.persistence.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.persistence.SearchableEncryptedStringConverter;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 실제 증권사 계좌 Entity입니다. */
@Getter
@Entity
@Table(name = "account", schema = "ACCT")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountEntity extends AuditableEntity {
	@Id
	@Column(name = "account_id", columnDefinition = "CHAR(36)")
	private String accountId;
	@Column(name = "customer_id", nullable = false, columnDefinition = "CHAR(36)")
	private String customerId;
	@Column(name = "broker", nullable = false, length = 20)
	private String broker;
	@Column(name = "account_number", nullable = false, length = 512)
	@Convert(converter = SearchableEncryptedStringConverter.class)
	private String accountNumber;
	@Column(name = "account_name", nullable = false, length = 100)
	private String accountName;
	@Column(name = "registered_amount", nullable = false, precision = 20, scale = 4)
	private BigDecimal registeredAmount;
	@Enumerated(EnumType.STRING)
	@Column(name = "currency", nullable = false, length = 3)
	private Currency currency;
	@OneToMany(mappedBy = "account", fetch = FetchType.LAZY)
	private List<VirtualAccountEntity> virtualAccounts = new ArrayList<>();

	@Builder
	public AccountEntity(
		final ObjectId accountId,
		final ObjectId customerId,
		final String broker,
		final String accountNumber,
		final String accountName,
		final BigDecimal registeredAmount,
		final Currency currency
	) {
		this.accountId = accountId.value();
		this.customerId = customerId.value();
		this.broker = broker;
		this.accountNumber = accountNumber;
		this.accountName = accountName;
		this.registeredAmount = registeredAmount;
		this.currency = currency;
	}

	public void withdraw(final BigDecimal amount) {
		registeredAmount = registeredAmount.subtract(amount);
	}

	public void deposit(final BigDecimal amount) {
		registeredAmount = registeredAmount.add(amount);
	}

	public void updateBalance(final BigDecimal amount, final Currency currency) {
		registeredAmount = amount;
		this.currency = currency;
	}
}