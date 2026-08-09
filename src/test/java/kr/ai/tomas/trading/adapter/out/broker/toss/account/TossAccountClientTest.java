package kr.ai.tomas.trading.adapter.out.broker.toss.account;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class TossAccountClientTest {

	private final String BASE_URL = "https://openapi.tossinvest.com";
	private final String PATH = "/api/v1/accounts";
	@InjectMocks
	private TossAccountClient tossAccountClient;
	@Mock
	private RestTemplate restTemplate;
	@Mock
	private TossBrokerProperties properties;

	@BeforeEach
	void setUp() {
		log.info("Preparing account client test. endpoint={}", BASE_URL + PATH);
		when(properties.getBaseUrl())
			.thenReturn(BASE_URL);

		when(properties.getFindAccountsPath())
			.thenReturn(PATH);
	}

	@Nested
	@DisplayName("findAccounts 메서드는")
	class FindAccountsTest {

		@Test
		@DisplayName("토스 계좌 조회 API를 호출하고 응답을 반환한다")
		void shouldReturnAccountsResponse() {
			/* given */
			String accessToken = "access-token";

			TossAccountsResponse expectedResponse = new TossAccountsResponse(List.of());
			log.info("Testing account lookup. endpoint={}, expectedAccountCount={}",
				BASE_URL + PATH, expectedResponse.tossAccounts().size());

			when(restTemplate.exchange(
				eq(BASE_URL + PATH),
				eq(HttpMethod.GET),
				org.mockito.ArgumentMatchers.<HttpEntity<Void>>any(),
				eq(TossAccountsResponse.class)
			)).thenReturn(ResponseEntity.ok(expectedResponse));

			/* when */
			TossAccountsResponse result =
				tossAccountClient.findAccounts(accessToken);
			log.info("Account lookup completed. actualAccountCount={}", result.tossAccounts().size());

			/* then */
			assertThat(result).isEqualTo(expectedResponse);

			ArgumentCaptor<HttpEntity<Void>> entityCaptor =
				ArgumentCaptor.forClass(HttpEntity.class);

			verify(restTemplate).exchange(
				eq(BASE_URL + PATH),
				eq(HttpMethod.GET),
				entityCaptor.capture(),
				eq(TossAccountsResponse.class)
			);

			HttpEntity<Void> requestEntity = entityCaptor.getValue();

			assertThat(requestEntity.getHeaders().getFirst("Authorization"))
				.isEqualTo("Bearer access-token");
			log.info("Verified account lookup request. hasAuthorization={}",
				requestEntity.getHeaders().getFirst("Authorization") != null);
		}
	}
}
