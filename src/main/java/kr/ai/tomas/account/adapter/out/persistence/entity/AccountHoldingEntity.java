package kr.ai.tomas.account.adapter.out.persistence.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import kr.ai.tomas.account.domain.type.Market;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.CompactUuid;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 계좌가 보유한 종목 Entity입니다. */
@Getter
@Entity
@Table(name = "account_holding", schema = "ACCT")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountHoldingEntity extends AuditableEntity {
	@EmbeddedId
	private AccountHoldingId id;
	@Column(name = "quantity", nullable = false, precision = 20, scale = 4)
	private BigDecimal quantity;
	@Column(name = "average_price", nullable = false, precision = 20, scale = 4)
	private BigDecimal averagePrice;
	@Enumerated(EnumType.STRING)
	@Column(name = "currency", nullable = false, length = 3)
	private Currency currency;

	@Builder
	public AccountHoldingEntity(
		final UUID accountId,
		final Market market,
		final String symbol,
		final BigDecimal quantity,
		final BigDecimal averagePrice,
		final Currency currency
	) {
		this.id = new AccountHoldingId(CompactUuid.compact(accountId), market, symbol);
		update(quantity, averagePrice, currency);
	}

	public void update(
		final BigDecimal quantity,
		final BigDecimal averagePrice,
		final Currency currency
	) {
		this.quantity = quantity;
		this.averagePrice = averagePrice;
		this.currency = currency;
	}
}
