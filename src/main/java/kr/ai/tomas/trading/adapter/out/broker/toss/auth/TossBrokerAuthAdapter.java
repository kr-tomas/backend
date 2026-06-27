package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.application.command.IssueAuthTokenCommand;
import kr.ai.tomas.trading.application.port.out.BrokerAuthTokenPort;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Adapter(type = AdapterType.OUT)
public class TossBrokerAuthAdapter implements BrokerAuthTokenPort {
	private final TossBrokerAuthTokenClient authTokenClient;

	@Override
	public AuthTokenResult issue(IssueAuthTokenCommand command) {
		TossIssueAuthTokenResponse response = authTokenClient.issue(command.clientId(), command.clientSecret());
		return response.toTossAuthToken()
			.toResult();
	}
}