package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.FindHoldingAssetsCommand;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult;

public interface BrokerAssetPort {
	/**
	 * 증권사 API를 통해 계좌의 보유 주식을 조회합니다.
	 *
	 * @param command 보유 주식 조회에 필요한 정보
	 * @return 보유 주식과 합산 평가 정보
	 */
	HoldingAssetsResult findHoldingAssets(FindHoldingAssetsCommand command);
}
