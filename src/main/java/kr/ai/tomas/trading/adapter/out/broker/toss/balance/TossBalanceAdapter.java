package kr.ai.tomas.trading.adapter.out.broker.toss.balance;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.application.port.out.BrokerBalancePort;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.BalanceResult;
import lombok.RequiredArgsConstructor;

@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class TossBalanceAdapter implements BrokerBalancePort {
	private final TossBalanceClient tossBalanceClient;
	private final TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	/**
	 * 토스증권 인증 토큰을 준비하고 계좌의 매수 가능 금액을 조회합니다.
	 *
	 * @param command 잔액 조회에 필요한 정보
	 * @return 조회된 매수 가능 금액
	 */
	@Override
	public BalanceResult findBalance(
		final FindBalanceCommand command
	) {
		AuthTokenResult authToken = tossBrokerAuthTokenProvider.provider();
		TossBalanceResponse response = tossBalanceClient.findBalance(new TossBalanceRequest(
			authToken.accessToken(), command.accountSequence(), command.currency()));
		return response.toResult();
	}
}
