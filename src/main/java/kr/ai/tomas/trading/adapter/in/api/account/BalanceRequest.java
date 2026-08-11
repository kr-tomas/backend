package kr.ai.tomas.trading.adapter.in.api.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.domain.type.Broker;

/**
 * 잔액 조회 API의 증권사, 계좌 순번과 통화를 묶습니다.
 *
 * @param broker 조회할 증권사 코드
 * @param accountSequence 조회할 계좌 순번
 * @param currency 조회할 통화
 */
public record BalanceRequest(
	@NotBlank String broker,
	@Positive int accountSequence,
	@NotNull Currency currency
) {
	/**
	 * API 요청을 잔액 조회 Command로 변환합니다.
	 *
	 * @return 잔액 조회 Command
	 */
	public FindBalanceCommand toCommand() {
		return new FindBalanceCommand(Broker.from(broker), accountSequence, currency);
	}
}
