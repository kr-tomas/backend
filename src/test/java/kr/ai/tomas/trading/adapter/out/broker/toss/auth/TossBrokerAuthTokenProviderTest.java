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

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.result.BrokerCredentialResult;
import kr.ai.tomas.trading.application.command.IssueAuthTokenCommand;
import kr.ai.tomas.trading.application.port.out.BrokerAuthTokenPersistencePort;
import kr.ai.tomas.trading.application.port.out.BrokerAuthTokenPort;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class TossBrokerAuthTokenProviderTest {

	@InjectMocks
	private TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	@Mock
	private BrokerAuthTokenPort brokerAuthTokenPort;

	@Mock
	private BrokerAuthTokenPersistencePort brokerAuthTokenPersistencePort;

	@Mock
	private FindCustomerConfigurationUseCase findCustomerConfigurationUseCase;

	private static final String CREDENTIAL_ID = "CUST-CSTM-20260823000000-aaaaaaaaaaa";

	private BrokerCredentialResult credential() {
		return new BrokerCredentialResult(ObjectId.of(CREDENTIAL_ID), "TOSS", "client-id", "client-secret");
	}

	@Nested
	@DisplayName("provider 메서드는")
	class ProviderTest {

		@Test
		@DisplayName("캐시에 만료되지 않은 토큰이 있으면 캐시의 토큰을 반환한다")
		void shouldReturnCachedTokenWhenValidTokenExistsInCache() {
			/* given */
			when(findCustomerConfigurationUseCase.findLatestBrokerCredential("TOSS"))
				.thenReturn(credential());
			AuthTokenResult cachedToken = new AuthTokenResult(
				Broker.TOSS,
				"cached-token",
				"Bearer",
				LocalDateTime.now().plusHours(1)
			);
			log.info("Testing cached token lookup. broker={}, expired={}",
				cachedToken.broker(), cachedToken.isExpired());

			when(brokerAuthTokenPersistencePort.findAuthTokenByBroker(Broker.TOSS, CREDENTIAL_ID))
				.thenReturn(Optional.of(cachedToken));

			/* when */
			AuthTokenResult result = tossBrokerAuthTokenProvider.provider();
			log.info("Cached token lookup result. broker={}, tokenType={}, expired={}",
				result.broker(), result.tokenType(), result.isExpired());

			/* then */
			assertThat(result).isEqualTo(cachedToken);

			verify(brokerAuthTokenPersistencePort)
				.findAuthTokenByBroker(Broker.TOSS, CREDENTIAL_ID);

			verify(brokerAuthTokenPort, never())
				.issue(any(IssueAuthTokenCommand.class));

			verify(brokerAuthTokenPersistencePort, never())
				.saveAuthToken(any(), anyString(), any());
		}

		@Test
		@DisplayName("캐시에 토큰이 없으면 토큰을 발급받아 저장한 후 반환한다")
		void shouldIssueAndCacheTokenWhenTokenDoesNotExistInCache() {
			/* given */
			when(findCustomerConfigurationUseCase.findLatestBrokerCredential("TOSS"))
				.thenReturn(credential());
			AuthTokenResult issuedToken = new AuthTokenResult(
				Broker.TOSS,
				"issued-token",
				"Bearer",
				LocalDateTime.now().plusHours(1)
			);

			AuthTokenResult savedToken = new AuthTokenResult(
				Broker.TOSS,
				"saved-token",
				"Bearer",
				LocalDateTime.now().plusHours(1)
			);
			log.info("Testing token issuance for cache miss. broker={}, cachePresent={}",
				Broker.TOSS, false);

			when(brokerAuthTokenPersistencePort.findAuthTokenByBroker(Broker.TOSS, CREDENTIAL_ID))
				.thenReturn(Optional.empty());
			when(brokerAuthTokenPort.issue(any(IssueAuthTokenCommand.class)))
				.thenReturn(issuedToken);

			when(brokerAuthTokenPersistencePort.saveAuthToken(Broker.TOSS, CREDENTIAL_ID, issuedToken))
				.thenReturn(savedToken);

			/* when */
			AuthTokenResult result = tossBrokerAuthTokenProvider.provider();
			log.info("Cache miss token result. broker={}, tokenType={}, expired={}",
				result.broker(), result.tokenType(), result.isExpired());

			/* then */
			assertThat(result).isEqualTo(savedToken);

			verifyIssueAuthTokenCommand();

			verify(brokerAuthTokenPersistencePort)
				.findAuthTokenByBroker(Broker.TOSS, CREDENTIAL_ID);

			verify(brokerAuthTokenPersistencePort)
				.saveAuthToken(Broker.TOSS, CREDENTIAL_ID, issuedToken);
		}

		@Test
		@DisplayName("캐시에 만료된 토큰이 있으면 토큰을 재발급받아 저장한 후 반환한다")
		void shouldIssueAndCacheTokenWhenCachedTokenIsExpired() {
			/* given */
			when(findCustomerConfigurationUseCase.findLatestBrokerCredential("TOSS"))
				.thenReturn(credential());
			AuthTokenResult expiredToken = new AuthTokenResult(
				Broker.TOSS,
				"expired-token",
				"Bearer",
				LocalDateTime.now().minusHours(1)
			);

			AuthTokenResult issuedToken = new AuthTokenResult(
				Broker.TOSS,
				"issued-token",
				"Bearer",
				LocalDateTime.now().plusHours(1)
			);

			AuthTokenResult savedToken = new AuthTokenResult(
				Broker.TOSS,
				"saved-token",
				"Bearer",
				LocalDateTime.now().plusHours(1)
			);
			log.info("Testing token reissue. broker={}, cachedTokenExpired={}",
				expiredToken.broker(), expiredToken.isExpired());

			when(brokerAuthTokenPersistencePort.findAuthTokenByBroker(Broker.TOSS, CREDENTIAL_ID))
				.thenReturn(Optional.of(expiredToken));
			when(brokerAuthTokenPort.issue(any(IssueAuthTokenCommand.class)))
				.thenReturn(issuedToken);

			when(brokerAuthTokenPersistencePort.saveAuthToken(Broker.TOSS, CREDENTIAL_ID, issuedToken))
				.thenReturn(savedToken);

			/* when */
			AuthTokenResult result = tossBrokerAuthTokenProvider.provider();
			log.info("Expired token replacement result. broker={}, tokenType={}, expired={}",
				result.broker(), result.tokenType(), result.isExpired());

			/* then */
			assertThat(result).isEqualTo(savedToken);

			verifyIssueAuthTokenCommand();

			verify(brokerAuthTokenPersistencePort)
				.findAuthTokenByBroker(Broker.TOSS, CREDENTIAL_ID);

			verify(brokerAuthTokenPersistencePort)
				.saveAuthToken(Broker.TOSS, CREDENTIAL_ID, issuedToken);
		}

		private void verifyIssueAuthTokenCommand() {
			ArgumentCaptor<IssueAuthTokenCommand> commandCaptor =
				ArgumentCaptor.forClass(IssueAuthTokenCommand.class);

			verify(brokerAuthTokenPort)
				.issue(commandCaptor.capture());

			IssueAuthTokenCommand command = commandCaptor.getValue();
			log.info("Captured token issue command. grantType={}, hasClientId={}, hasClientSecret={}",
				command.grantType(), command.clientId() != null, command.clientSecret() != null);

			assertThat(command.clientId()).isEqualTo("client-id");
			assertThat(command.clientSecret()).isEqualTo("client-secret");
			assertThat(command.grantType()).isEqualTo("client_credentials");
		}
	}
}
