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

	/**
	 * 토스증권 인증 클라이언트로 액세스 토큰을 발급하고 애플리케이션 결과로 변환합니다.
	 *
	 * @param command 토큰 발급에 필요한 클라이언트 인증 정보
	 * @return 발급된 토스증권 인증 토큰 결과
	 */
	@Override
	public AuthTokenResult issue(IssueAuthTokenCommand command) {
		TossIssueAuthTokenResponse response = authTokenClient.issue(command.clientId(), command.clientSecret());
		return response.toTossAuthToken()
			.toResult();
	}
}