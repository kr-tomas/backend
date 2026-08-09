package kr.ai.tomas.trading.adapter.out.broker.toss.account;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindAccountsCommand;
import kr.ai.tomas.trading.application.port.out.BrokerAccountPort;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.BrokerAccountsResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Adapter(type = AdapterType.OUT)
public class TossAccountAdapter implements BrokerAccountPort {
	private final TossAccountClient tossAccountClient;
	private final TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	/**
	 * 토스 증권 API를 통해 사용자의 계좌 목록을 조회한다.
	 *
	 * @param command 계좌 조회에 필요한 요청 정보
	 * @return 조회된 토스 증권 계좌 정보
	 */
	@Override
	public BrokerAccountsResult findAccounts(
		final FindAccountsCommand command
	) {
		AuthTokenResult authTokenResult = tossBrokerAuthTokenProvider.provider();
		TossAccountsResponse response = tossAccountClient.findAccounts(authTokenResult.accessToken());
		return response.toResult();
	}
}