package kr.ai.tomas.trading.adapter.out.broker.toss.account;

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

import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindAccountsCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.BrokerAccountResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class TossAccountAdapterTest {

	@InjectMocks
	private TossAccountAdapter tossAccountAdapter;

	@Mock
	private TossAccountClient tossAccountClient;

	@Mock
	private TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	@Nested
	@DisplayName("findAccounts 메서드는")
	class FindAccountsTest {

		@Test
		@DisplayName("토큰을 발급받아 토스 계좌를 조회하고 BrokerAccountResult를 반환한다")
		void shouldReturnBrokerAccountResult() {
			/* given */
			FindAccountsCommand command = new FindAccountsCommand(Broker.TOSS);
			log.info("Testing account adapter. broker={}", command.broker());

			AuthTokenResult authToken = new AuthTokenResult(
				Broker.TOSS,
				"access-token",
				"Bearer",
				LocalDateTime.now().plusHours(1)
			);

			TossAccountsResponse response = mock(TossAccountsResponse.class);
			BrokerAccountResult expectedResult = mock(BrokerAccountResult.class);

			when(tossBrokerAuthTokenProvider.provider())
				.thenReturn(authToken);

			when(tossAccountClient.findAccounts(authToken.accessToken()))
				.thenReturn(response);

			when(response.toResult())
				.thenReturn(expectedResult);

			/* when */
			BrokerAccountResult result = tossAccountAdapter.findAccounts(command);
			log.info("Account adapter returned result. resultType={}", result.getClass().getSimpleName());

			/* then */
			assertThat(result).isEqualTo(expectedResult);

			verify(tossBrokerAuthTokenProvider)
				.provider();

			verify(tossAccountClient)
				.findAccounts(authToken.accessToken());

			verify(response)
				.toResult();
			log.info("Verified token provider, account client, and response conversion interactions.");
		}
	}
}
