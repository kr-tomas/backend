package kr.ai.tomas.account.adapter.out.persistence.entity;

import java.io.Serializable;

import kr.ai.tomas.account.domain.type.Market;

/** {@link AccountHoldingEntity}의 복합키(계좌 ID, 거래소, 종목코드)입니다. */
public record AccountHoldingId(String accountId, Market market, String symbol) implements Serializable {
}
