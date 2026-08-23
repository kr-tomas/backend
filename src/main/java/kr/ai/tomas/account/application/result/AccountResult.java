package kr.ai.tomas.account.application.result;

import java.math.BigDecimal;
import java.util.List;

import kr.ai.tomas.account.domain.type.Market;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.ObjectId;
import lombok.Builder;

/**
 * 실제 증권사 계좌의 등록 정보, 가상 계좌, 보유 종목입니다.
 *
 * <p>{@code accountSequence}는 토스증권 계좌에만 존재하는 계좌 일련번호이며 그 외 계좌에서는 null입니다.
 */
@Builder
public record AccountResult(
	ObjectId accountId,
	String broker,
	String accountNumber,
	String accountName,
	Integer accountSequence,
	BigDecimal registeredAmount,
	Currency currency,
	List<VirtualAccount> virtualAccounts,
	List<Holding> holdings
) {
	/** 실제 증권사 계좌 하위의 가상 계좌입니다. */
	@Builder
	public record VirtualAccount(
		ObjectId accountId,
		String accountNumber,
		String accountName,
		BigDecimal registeredAmount,
		Currency currency
	) {
	}

	/** 계좌가 보유한 종목입니다. */
	@Builder
	public record Holding(
		Market market,
		String symbol,
		BigDecimal quantity,
		BigDecimal averagePrice,
		Currency currency
	) {
	}
}
