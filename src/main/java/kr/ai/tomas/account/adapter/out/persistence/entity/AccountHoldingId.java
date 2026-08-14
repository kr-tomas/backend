package kr.ai.tomas.account.adapter.out.persistence.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import kr.ai.tomas.account.domain.type.Market;

/** {@link AccountHoldingEntity}의 복합키(계좌 ID, 거래소, 종목코드)입니다. */
@Embeddable
public record AccountHoldingId(
	@Column(name = "account_id", columnDefinition = "CHAR(32)")
	String accountId,
	@Enumerated(EnumType.STRING)
	@Column(name = "market", length = 10)
	Market market,
	@Column(name = "symbol", length = 6)
	String symbol
) implements Serializable {
}
