package kr.ai.tomas.trading.adapter.out.broker.toss.balance;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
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
import kr.ai.tomas.common.currency.Currency;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class TossBalanceClientTest {
	private static final String BASE_URL = "https://openapi.tossinvest.com";
	private static final String PATH = "/api/v1/buying-power";

	@InjectMocks
	private TossBalanceClient tossBalanceClient;

	@Mock
	private RestTemplate restTemplate;

	@Mock
	private TossBrokerProperties properties;

	/**
	 * 통화 쿼리와 인증 및 계좌 헤더를 포함해 토스증권 API를 호출하는지 검증합니다.
	 */
	@Test
	@DisplayName("토스증권 매수 가능 금액 API를 호출한다")
	void 토스증권_매수_가능_금액_API를_호출한다() {
		/* given */
		String uri = BASE_URL + PATH + "?currency=KRW";
		TossBalanceResponse expected = new TossBalanceResponse(
			new TossBalanceResponse.TossBalance(Currency.KRW, new BigDecimal("150000.00"))
		);
		TossBalanceRequest request = new TossBalanceRequest("access-token", 1, Currency.KRW);
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
		when(properties.getFindBuyingPowerPath()).thenReturn(PATH);
		when(restTemplate.exchange(
			eq(uri),
			eq(HttpMethod.GET),
			org.mockito.ArgumentMatchers.<HttpEntity<Void>>any(),
			eq(TossBalanceResponse.class)
		)).thenReturn(ResponseEntity.ok(expected));
		log.info("토스증권 매수 가능 금액 API 호출을 테스트합니다. uri={}, currency={}", uri, Currency.KRW);

		/* when */
		TossBalanceResponse actual = tossBalanceClient.findBalance(request);
		log.info("토스증권 API 응답을 확인합니다. currency={}, cashBuyingPower={}",
			actual.tossBalance().currency(), actual.tossBalance().cashBuyingPower());

		/* then */
		assertThat(actual).isEqualTo(expected);
		ArgumentCaptor<HttpEntity<Void>> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);
		verify(restTemplate).exchange(
			eq(uri),
			eq(HttpMethod.GET),
			entityCaptor.capture(),
			eq(TossBalanceResponse.class)
		);
		assertThat(entityCaptor.getValue().getHeaders().getFirst("Authorization"))
			.isEqualTo("Bearer access-token");
		assertThat(entityCaptor.getValue().getHeaders().getFirst("X-Tossinvest-Account"))
			.isEqualTo("1");
		log.info("요청 헤더를 검증했습니다. hasAuthorization={}, hasAccountHeader={}",
			entityCaptor.getValue().getHeaders().containsHeader("Authorization"),
			entityCaptor.getValue().getHeaders().containsHeader("X-Tossinvest-Account"));
	}
}
