package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossApiExecutor;
import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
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

	@Spy
	private TossApiExecutor apiExecutor = new TossApiExecutor(new TossErrorTranslator());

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

		/**
		 * 토스증권이 인증 오류를 응답하면 트레이딩 예외로 변환하는지 검증합니다.
		 */
		@Test
		void 토스증권이_인증_오류를_응답하면_트레이딩_예외로_변환한다() {
			/* given */
			String baseUrl = "https://openapi.tossinvest.com";
			String issueTokenPath = "/oauth2/token";

			when(properties.getBaseUrl())
				.thenReturn(baseUrl);

			when(properties.getIssueTokenPath())
				.thenReturn(issueTokenPath);

			when(restTemplate.postForEntity(
				org.mockito.ArgumentMatchers.eq(baseUrl + issueTokenPath),
				org.mockito.ArgumentMatchers.any(HttpEntity.class),
				org.mockito.ArgumentMatchers.eq(TossIssueAuthTokenResponse.class)
			)).thenThrow(HttpClientErrorException.create(
				HttpStatus.UNAUTHORIZED, "Unauthorized", null, null, null));
			log.info("Testing auth token failure. status={}", HttpStatus.UNAUTHORIZED.value());

			/* when */
			/* then */
			assertThatThrownBy(() -> tossBrokerAuthTokenClient.issue("client-id", "client-secret"))
				.isInstanceOf(TradingException.class)
				.extracting("code")
				.isEqualTo(TradingErrorCode.TOSS_AUTHENTICATION_FAILED.getCode());
		}
	}
}
