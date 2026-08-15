package kr.ai.tomas.account.adapter.out.persistence.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import kr.ai.tomas.account.domain.type.Market;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.CompactUuid;
import kr.ai.tomas.common.persistence.EncryptedStringConverter;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 계좌별 거래 내역 Entity입니다. */
@Getter
@Entity
@Table(name = "account_transaction", schema = "ACCT")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountTransactionEntity extends AuditableEntity {
	@Id
	@Column(name = "transaction_id", columnDefinition = "CHAR(32)")
	private String transactionId;
	@Column(name = "account_id", nullable = false, columnDefinition = "CHAR(32)")
	private String accountId;
	@Column(name = "account_number", nullable = false, length = 512)
	@Convert(converter = EncryptedStringConverter.class)
	private String accountNumber;
	@Column(name = "broker_transaction_id", length = 512)
	@Convert(converter = EncryptedStringConverter.class)
	private String brokerTransactionId;
	@Column(name = "transaction_type", nullable = false, length = 30)
	private String transactionType;
	@Enumerated(EnumType.STRING)
	@Column(name = "market", length = 10)
	private Market market;
	@Column(name = "symbol", length = 6)
	private String symbol;
	@Column(name = "quantity", precision = 20, scale = 4)
	private BigDecimal quantity;
	@Column(name = "unit_price", precision = 20, scale = 4)
	private BigDecimal unitPrice;
	@Column(name = "amount", nullable = false, precision = 20, scale = 4)
	private BigDecimal amount;
	@Enumerated(EnumType.STRING)
	@Column(name = "currency", nullable = false, length = 3)
	private Currency currency;
	@Column(name = "transacted_at", nullable = false)
	private Instant transactedAt;

	@Builder
	public AccountTransactionEntity(
		final UUID transactionId,
		final UUID accountId,
		final String accountNumber,
		final String brokerTransactionId,
		final String transactionType,
		final Market market,
		final String symbol,
		final BigDecimal quantity,
		final BigDecimal unitPrice,
		final BigDecimal amount,
		final Currency currency,
		final Instant transactedAt
	) {
		this.transactionId = CompactUuid.compact(transactionId);
		this.accountId = CompactUuid.compact(accountId);
		this.accountNumber = accountNumber;
		this.brokerTransactionId = brokerTransactionId;
		this.transactionType = transactionType;
		this.market = market;
		this.symbol = symbol;
		this.quantity = quantity;
		this.unitPrice = unitPrice;
		this.amount = amount;
		this.currency = currency;
		this.transactedAt = transactedAt;
	}
}
