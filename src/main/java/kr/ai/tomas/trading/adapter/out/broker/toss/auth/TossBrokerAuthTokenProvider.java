package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import java.util.Optional;

import org.springframework.stereotype.Service;

import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.application.command.IssueAuthTokenCommand;
import kr.ai.tomas.trading.application.port.out.BrokerAuthTokenPersistencePort;
import kr.ai.tomas.trading.application.port.out.BrokerAuthTokenPort;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class TossBrokerAuthTokenProvider {
	private static final String GRANT_TYPE = "client_credentials";

	private final BrokerAuthTokenPort tossBrokerAuthAdapter;
	private final BrokerAuthTokenPersistencePort brokerAuthTokenPersistencePort;

	private final TossBrokerProperties properties;

	/**
	 * 캐시된 토스증권 인증 토큰을 반환하고, 토큰이 없거나 만료된 경우 새로 발급합니다.
	 *
	 * @return 사용 가능한 토스증권 인증 토큰
	 */
	public AuthTokenResult provider() {
		Optional<AuthTokenResult> authTokenByBroker = brokerAuthTokenPersistencePort.findAuthTokenByBroker(Broker.TOSS);
		if (authTokenByBroker.isEmpty() || authTokenByBroker.get().isExpired()) {
			return issueAuthToken();
		}
		return authTokenByBroker.get();
	}

	/**
	 * 설정된 클라이언트 인증 정보로 새 토큰을 발급하고 영속화합니다.
	 *
	 * @return 저장된 신규 토스증권 인증 토큰
	 */
	private AuthTokenResult issueAuthToken() {
		IssueAuthTokenCommand command = new IssueAuthTokenCommand(
			properties.getClientId(),
			properties.getClientSecret(),
			GRANT_TYPE
		);

		AuthTokenResult authToken = tossBrokerAuthAdapter.issue(command);
		return brokerAuthTokenPersistencePort.saveAuthToken(
			Broker.TOSS,
			authToken
		);
	}
}