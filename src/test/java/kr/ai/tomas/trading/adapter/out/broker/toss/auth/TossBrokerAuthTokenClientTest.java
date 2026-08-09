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
import lombok.extern.slf4j.Slf4j;

@Slf4j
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
			/* given */
			String clientId = "client-id";
			String clientSecret = "client-secret";
			String baseUrl = "https://openapi.tossinvest.com";
			String issueTokenPath = "/oauth2/token";
			log.info("Testing auth token client. endpoint={}, grantType={}",
				baseUrl + issueTokenPath, "client_credentials");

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

			/* when */
			TossIssueAuthTokenResponse result =
				tossBrokerAuthTokenClient.issue(clientId, clientSecret);
			log.info("Auth token client response. tokenType={}, expiresIn={}",
				result.tokenType(), result.expiresIn());

			/* then */
			assertThat(result).isEqualTo(expectedResponse);

			verify(restTemplate).postForEntity(
				org.mockito.ArgumentMatchers.eq(baseUrl + issueTokenPath),
				org.mockito.ArgumentMatchers.any(HttpEntity.class),
				org.mockito.ArgumentMatchers.eq(TossIssueAuthTokenResponse.class)
			);
			log.info("Verified auth token API invocation without logging credentials or tokens.");
		}
	}
}
