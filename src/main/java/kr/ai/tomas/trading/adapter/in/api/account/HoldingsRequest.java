package kr.ai.tomas.trading.adapter.in.api.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import kr.ai.tomas.trading.application.command.FindHoldingAssetsCommand;
import kr.ai.tomas.trading.domain.type.Broker;

/**
 * 보유 종목 조회 API의 증권사, 계좌 순번과 선택 종목을 묶습니다.
 *
 * @param broker 조회할 증권사 코드
 * @param accountSequence 조회할 계좌 순번
 * @param symbol 선택적으로 조회할 종목 심볼
 */
public record HoldingsRequest(
	@NotBlank String broker,
	@Positive int accountSequence,
	@Pattern(regexp = "^[A-Za-z0-9.\\-]+$") String symbol
) {
	/**
	 * API 요청을 보유 종목 조회 Command로 변환합니다.
	 *
	 * @return 보유 종목 조회 Command
	 */
	public FindHoldingAssetsCommand toCommand() {
		return new FindHoldingAssetsCommand(Broker.from(broker), accountSequence, symbol);
	}
}
