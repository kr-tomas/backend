package kr.ai.tomas.trading.application.service;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.trading.application.command.FindAccountsCommand;
import kr.ai.tomas.trading.application.port.in.FindAccountsUseCase;
import kr.ai.tomas.trading.application.port.out.BrokerAccountPort;
import kr.ai.tomas.trading.application.result.BrokerAccountsResult;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class FindAccountsService implements FindAccountsUseCase {
	private final BrokerAccountPort brokerAccountPort;

	/**
	 * 증권사 계좌 조회 포트를 통해 사용 가능한 계좌 목록을 조회합니다.
	 *
	 * @param command 계좌 조회에 필요한 정보
	 * @return 조회된 브로커 계좌 목록
	 */
	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public BrokerAccountsResult findAccounts(
		final FindAccountsCommand command
	) {
		return brokerAccountPort.findAccounts(command);
	}
}
