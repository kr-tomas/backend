package kr.ai.tomas.trading.adapter.out.broker.toss.exchangerate;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindExchangeRateCommand;
import kr.ai.tomas.trading.application.port.out.BrokerExchangeRatePort;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.ExchangeRateResult;
import lombok.RequiredArgsConstructor;

@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class TossExchangeRateAdapter implements BrokerExchangeRatePort {
	private final TossExchangeRateClient tossExchangeRateClient;
	private final TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	/**
	 * 토스증권 인증 토큰을 준비하고 두 통화 사이의 환율을 조회합니다.
	 *
	 * @param command 환율 조회 조건
	 * @return 조회된 환율
	 */
	@Override
	public ExchangeRateResult findExchangeRate(final FindExchangeRateCommand command) {
		final AuthTokenResult authToken = tossBrokerAuthTokenProvider.provider();
		final TossExchangeRateResponse response = tossExchangeRateClient.findExchangeRate(
			new TossExchangeRateRequest(
				authToken.accessToken(),
				command.baseCurrency(),
				command.quoteCurrency(),
				command.dateTime()
			)
		);
		return response.toResult();
	}
}
