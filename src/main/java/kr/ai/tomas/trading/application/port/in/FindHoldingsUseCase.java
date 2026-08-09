package kr.ai.tomas.trading.application.port.in;

import kr.ai.tomas.trading.application.command.FindHoldingAssetsCommand;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult;

public interface FindHoldingsUseCase {
	/**
	 * 지정한 증권 계좌의 보유 주식과 합산 평가 정보를 조회합니다.
	 *
	 * @param command 보유 주식 조회에 필요한 정보
	 * @return 보유 주식과 합산 평가 정보
	 */
	HoldingAssetsResult findHoldings(FindHoldingAssetsCommand command);
}
