package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.application.command.IssueAuthTokenCommand;
import kr.ai.tomas.trading.application.port.out.BrokerAuthTokenPersistencePort;
import kr.ai.tomas.trading.application.port.out.BrokerAuthTokenPort;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.type.Broker;

@ExtendWith(MockitoExtension.class)
class TossBrokerAuthTokenProviderTest {

	@InjectMocks
	private TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	@Mock
	private BrokerAuthTokenPort brokerAuthTokenPort;

	@Mock
	private BrokerAuthTokenPersistencePort brokerAuthTokenPersistencePort;

	@Mock
	private TossBrokerProperties properties;

	@Nested
	@DisplayName("provider 메서드는")
	class ProviderTest {

		@Test
		@DisplayName("캐시에 토큰이 있으면 캐시의 토큰을 반환한다")
		void shouldReturnCachedTokenWhenTokenExistsInCache() {
			/* Given */
			AuthTokenResult cachedToken = new AuthTokenResult(
				Broker.TOSS,
				"token",
				"Bearer",
				LocalDateTime.now().plusHours(1)
			);

			when(brokerAuthTokenPersistencePort.findAuthTokenByBroker(Broker.TOSS))
				.thenReturn(Optional.of(cachedToken));

			/* When */
			AuthTokenResult result = tossBrokerAuthTokenProvider.provider();

			/* Then */
			assertThat(result).isEqualTo(cachedToken);

			verify(brokerAuthTokenPersistencePort)
				.findAuthTokenByBroker(Broker.TOSS);

			verify(brokerAuthTokenPort, never())
				.issue(any(IssueAuthTokenCommand.class));

			verify(brokerAuthTokenPersistencePort, never())
				.saveAuthToken(any(), any());
		}

		@Test
		@DisplayName("캐시에 토큰이 없으면 토큰을 발급받아 저장한 후 반환한다")
		void shouldIssueAndCacheTokenWhenTokenDoesNotExistInCache() {
			/* Given */
			AuthTokenResult issuedToken = new AuthTokenResult(
				Broker.TOSS,
				"token",
				"Bearer",
				LocalDateTime.now().plusHours(1)
			);

			AuthTokenResult savedToken = new AuthTokenResult(
				Broker.TOSS,
				"token",
				"Bearer",
				LocalDateTime.now().plusHours(1)
			);

			when(brokerAuthTokenPersistencePort.findAuthTokenByBroker(Broker.TOSS))
				.thenReturn(Optional.empty());

			when(properties.getClientId())
				.thenReturn("client-id");

			when(properties.getClientSecret())
				.thenReturn("client-secret");

			when(brokerAuthTokenPort.issue(any(IssueAuthTokenCommand.class)))
				.thenReturn(issuedToken);

			when(brokerAuthTokenPersistencePort.saveAuthToken(Broker.TOSS, issuedToken))
				.thenReturn(savedToken);

			/* When */
			AuthTokenResult result = tossBrokerAuthTokenProvider.provider();

			/* Then */
			assertThat(result).isEqualTo(savedToken);

			verify(brokerAuthTokenPersistencePort)
				.findAuthTokenByBroker(Broker.TOSS);

			ArgumentCaptor<IssueAuthTokenCommand> commandCaptor =
				ArgumentCaptor.forClass(IssueAuthTokenCommand.class);

			verify(brokerAuthTokenPort)
				.issue(commandCaptor.capture());

			IssueAuthTokenCommand command = commandCaptor.getValue();

			assertThat(command.clientId()).isEqualTo("client-id");
			assertThat(command.clientSecret()).isEqualTo("client-secret");
			assertThat(command.grantType()).isEqualTo("client_credentials");

			verify(brokerAuthTokenPersistencePort)
				.saveAuthToken(Broker.TOSS, issuedToken);
		}
	}
}