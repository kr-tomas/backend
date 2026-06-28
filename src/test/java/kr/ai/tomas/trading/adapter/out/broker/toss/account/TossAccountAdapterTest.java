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
			/* Given */
			FindAccountsCommand command = new FindAccountsCommand(Broker.TOSS);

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

			/* When */
			BrokerAccountResult result = tossAccountAdapter.findAccounts(command);

			/* Then */
			assertThat(result).isEqualTo(expectedResult);

			verify(tossBrokerAuthTokenProvider)
				.provider();

			verify(tossAccountClient)
				.findAccounts(authToken.accessToken());

			verify(response)
				.toResult();
		}
	}
}