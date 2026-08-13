package kr.ai.tomas.account.adapter.out.persistence.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import kr.ai.tomas.account.domain.type.Market;
import kr.ai.tomas.common.persistence.AuditableEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 계좌가 보유한 종목 Entity입니다. */
@Getter
@Entity
@Table(name = "account_holding", schema = "ACCT")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountHoldingEntity extends AuditableEntity {
	@Id
	@Column(name = "holding_id", columnDefinition = "CHAR(32)")
	private String holdingId;
	@Column(name = "account_id", nullable = false, columnDefinition = "CHAR(32)")
	private String accountId;
	@Enumerated(EnumType.STRING)
	@Column(name = "market", nullable = false, length = 10)
	private Market market;
	@Column(name = "symbol", nullable = false, length = 6)
	private String symbol;
	@Column(name = "quantity", nullable = false, precision = 20, scale = 4)
	private BigDecimal quantity;
	@Column(name = "average_price", nullable = false, precision = 20, scale = 4)
	private BigDecimal averagePrice;
	@Column(name = "currency", nullable = false, length = 3)
	private String currency;

	public AccountHoldingEntity(
		final UUID holdingId,
		final UUID accountId,
		final Market market,
		final String symbol,
		final BigDecimal quantity,
		final BigDecimal averagePrice,
		final String currency
	) {
		this.holdingId = compact(holdingId);
		this.accountId = compact(accountId);
		this.market = market;
		this.symbol = symbol;
		update(quantity, averagePrice, currency);
	}

	public void update(
		final BigDecimal quantity,
		final BigDecimal averagePrice,
		final String currency
	) {
		this.quantity = quantity;
		this.averagePrice = averagePrice;
		this.currency = currency;
	}

	private String compact(final UUID id) {
		return id.toString().replace("-", "");
	}
}
