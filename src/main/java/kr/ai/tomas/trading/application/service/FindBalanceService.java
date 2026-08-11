package kr.ai.tomas.trading.application.service;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.application.port.in.FindBalanceUseCase;
import kr.ai.tomas.trading.application.port.out.BrokerBalancePort;
import kr.ai.tomas.trading.application.result.BalanceResult;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class FindBalanceService implements FindBalanceUseCase {
	private final BrokerBalancePort brokerBalancePort;

	/**
	 * 증권사 잔액 조회 포트를 통해 매수 가능 금액을 조회합니다.
	 *
	 * @param command 잔액 조회에 필요한 정보
	 * @return 조회된 매수 가능 금액
	 */
	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public BalanceResult findBalance(
		final FindBalanceCommand command
	) {
		return brokerBalancePort.findBalance(command);
	}
}
