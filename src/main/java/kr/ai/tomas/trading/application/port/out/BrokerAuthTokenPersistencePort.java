package kr.ai.tomas.trading.application.port.out;

import java.util.Optional;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.type.Broker;

@UseCase
public interface BrokerAuthTokenPersistencePort {
	/**
	 * 브로커의 인증 토큰을 저장합니다.
	 *
	 * @param broker 토큰을 저장할 브로커
	 * @param authTokenResult 저장할 인증 토큰
	 * @return 저장된 인증 토큰
	 */
	AuthTokenResult saveAuthToken(Broker broker, String credentialId, AuthTokenResult authTokenResult);

	/**
	 * 브로커에 저장된 인증 토큰을 조회합니다.
	 *
	 * @param broker 토큰을 조회할 브로커
	 * @return 저장된 인증 토큰이 있으면 해당 토큰, 없으면 빈 값
	 */
	Optional<AuthTokenResult> findAuthTokenByBroker(Broker broker, String credentialId);
}
