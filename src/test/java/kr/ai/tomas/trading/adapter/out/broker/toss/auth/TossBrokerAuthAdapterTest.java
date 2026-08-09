package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.trading.application.command.IssueAuthTokenCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class TossBrokerAuthAdapterTest {

	@InjectMocks
	private TossBrokerAuthAdapter tossBrokerAuthAdapter;

	@Mock
	private TossBrokerAuthTokenClient authTokenClient;

	@Nested
	@DisplayName("issue 메서드는")
	class IssueTest {

		@Test
		@DisplayName("토스 인증 토큰을 발급받아 AuthTokenResult로 변환한다")
		void shouldIssueAuthTokenAndConvertToResult() {
			/* given */
			IssueAuthTokenCommand command = new IssueAuthTokenCommand(
				"client-id",
				"client-secret",
				"client_credentials"
			);
			log.info("Testing auth adapter. grantType={}", command.grantType());

			TossIssueAuthTokenResponse response = new TossIssueAuthTokenResponse(
				"access-token",
				"Bearer",
				3600
			);

			when(authTokenClient.issue(command.clientId(), command.clientSecret()))
				.thenReturn(response);

			/* when */
			AuthTokenResult result = tossBrokerAuthAdapter.issue(command);
			log.info("Auth adapter result. broker={}, tokenType={}, expiresAt={}",
				result.broker(), result.tokenType(), result.expiresIn());

			/* then */
			assertThat(result).isNotNull();
			assertThat(result.broker()).isEqualTo(Broker.TOSS);
			assertThat(result.accessToken()).isEqualTo("access-token");
			assertThat(result.tokenType()).isEqualTo("Bearer");
			assertThat(result.expiresIn()).isAfter(LocalDateTime.now());

			verify(authTokenClient)
				.issue(command.clientId(), command.clientSecret());
			log.info("Verified auth client invocation without logging credentials.");
		}
	}
}
