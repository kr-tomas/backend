package kr.ai.tomas.trading.application.service;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.trading.application.command.FindHoldingAssetsCommand;
import kr.ai.tomas.trading.application.port.in.FindHoldingsUseCase;
import kr.ai.tomas.trading.application.port.out.BrokerAssetPort;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class FindHoldingsService implements FindHoldingsUseCase {
	private final BrokerAssetPort brokerAssetPort;

	/**
	 * 증권사 보유 주식 조회 포트를 통해 계좌 자산을 조회합니다.
	 *
	 * @param command 보유 주식 조회에 필요한 정보
	 * @return 보유 주식과 합산 평가 정보
	 */
	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public HoldingAssetsResult findHoldings(
		final FindHoldingAssetsCommand command
	) {
		return brokerAssetPort.findHoldingAssets(command);
	}
}
