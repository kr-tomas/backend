package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;

@ExtendWith(MockitoExtension.class)
class TossBrokerAuthTokenClientTest {

	@InjectMocks
	private TossBrokerAuthTokenClient tossBrokerAuthTokenClient;

	@Mock
	private RestTemplate restTemplate;

	@Mock
	private TossBrokerProperties properties;

	@Nested
	@DisplayName("issue 메서드는")
	class IssueTest {

		@Test
		@DisplayName("토스 인증 토큰 발급 API를 호출하고 응답을 반환한다")
		void shouldCallTossAuthTokenApiAndReturnResponse() {
			/* Given */
			String clientId = "client-id";
			String clientSecret = "client-secret";
			String baseUrl = "https://openapi.tossinvest.com";
			String issueTokenPath = "/oauth2/token";

			TossIssueAuthTokenResponse expectedResponse =
				new TossIssueAuthTokenResponse("access-token", "token-type", 3600);

			when(properties.getBaseUrl())
				.thenReturn(baseUrl);

			when(properties.getIssueTokenPath())
				.thenReturn(issueTokenPath);

			when(restTemplate.postForEntity(
				org.mockito.ArgumentMatchers.eq(baseUrl + issueTokenPath),
				org.mockito.ArgumentMatchers.any(HttpEntity.class),
				org.mockito.ArgumentMatchers.eq(TossIssueAuthTokenResponse.class)
			)).thenReturn(ResponseEntity.ok(expectedResponse));

			/* When */
			TossIssueAuthTokenResponse result =
				tossBrokerAuthTokenClient.issue(clientId, clientSecret);

			/* Then */
			assertThat(result).isEqualTo(expectedResponse);

			verify(restTemplate).postForEntity(
				org.mockito.ArgumentMatchers.eq(baseUrl + issueTokenPath),
				org.mockito.ArgumentMatchers.any(HttpEntity.class),
				org.mockito.ArgumentMatchers.eq(TossIssueAuthTokenResponse.class)
			);
		}
	}
}