package kr.ai.tomas.trading.application.port.out;

import java.util.Optional;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.type.Broker;

@UseCase
public interface BrokerAuthTokenPersistencePort {
	AuthTokenResult saveAuthToken(Broker broker, AuthTokenResult authTokenResult);

	Optional<AuthTokenResult> findAuthTokenByBroker(Broker broker);
}