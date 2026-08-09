package kr.ai.tomas.trading.application.port.in;

import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.application.result.BalanceResult;

public interface FindBalanceUseCase {
	/**
	 * 지정한 증권 계좌의 통화별 매수 가능 금액을 조회합니다.
	 *
	 * @param command 잔액 조회에 필요한 정보
	 * @return 조회된 매수 가능 금액
	 */
	BalanceResult findBalance(FindBalanceCommand command);
}
