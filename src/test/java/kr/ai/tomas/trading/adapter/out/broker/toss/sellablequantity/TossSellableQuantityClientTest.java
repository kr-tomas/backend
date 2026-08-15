package kr.ai.tomas.trading.adapter.out.broker.toss.sellablequantity;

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
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.trading.adapter.out.broker.toss.TossApiExecutor;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossRequestFactory;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class TossSellableQuantityClientTest {
	private static final String BASE_URL = "https://openapi.tossinvest.com";
	private static final String PATH = "/api/v1/sellable-quantity";

	@InjectMocks
	private TossSellableQuantityClient tossSellableQuantityClient;

	@Mock
	private RestTemplate restTemplate;

	@Mock
	private TossBrokerProperties properties;

	@Spy
	private TossRequestFactory requestFactory = new TossRequestFactory();

	@Spy
	private TossApiExecutor apiExecutor = new TossApiExecutor(new TossErrorTranslator());

	/**
	 * 종목 심볼 쿼리와 인증 및 계좌 헤더를 포함해 토스증권 API를 호출하는지 검증합니다.
	 */
	@Test
	@DisplayName("토스증권 매도 가능 수량 API를 호출한다")
	void 토스증권_매도_가능_수량_API를_호출한다() {
		/* given */
		String uri = BASE_URL + PATH + "?symbol=005930";
		TossSellableQuantityResponse expected = new TossSellableQuantityResponse(
			new TossSellableQuantityResponse.TossSellableQuantity(new BigDecimal("100"))
		);
		TossSellableQuantityRequest request =
			new TossSellableQuantityRequest("access-token", 1, new Symbol("005930"));
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
		when(properties.getFindSellableQuantityPath()).thenReturn(PATH);
		when(restTemplate.exchange(
			eq(uri),
			eq(HttpMethod.GET),
			org.mockito.ArgumentMatchers.<HttpEntity<Void>>any(),
			eq(TossSellableQuantityResponse.class)
		)).thenReturn(ResponseEntity.ok(expected));
		log.info("토스증권 매도 가능 수량 API 호출을 테스트합니다. uri={}", uri);

		/* when */
		TossSellableQuantityResponse actual = tossSellableQuantityClient.findSellableQuantity(request);
		log.info("토스증권 API 응답을 확인합니다. sellableQuantity={}", actual.result().sellableQuantity());

		/* then */
		assertThat(actual).isEqualTo(expected);
		ArgumentCaptor<HttpEntity<Void>> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);
		verify(restTemplate).exchange(
			eq(uri),
			eq(HttpMethod.GET),
			entityCaptor.capture(),
			eq(TossSellableQuantityResponse.class)
		);
		assertThat(entityCaptor.getValue().getHeaders().getFirst("Authorization"))
			.isEqualTo("Bearer access-token");
		assertThat(entityCaptor.getValue().getHeaders().getFirst("X-Tossinvest-Account"))
			.isEqualTo("1");
	}

	/**
	 * 보유하지 않은 종목을 조회하면 매도 가능 수량 0을 그대로 반환하는지 검증합니다.
	 */
	@Test
	@DisplayName("보유하지 않은 종목을 조회하면 매도 가능 수량 0을 반환한다")
	void 보유하지_않은_종목을_조회하면_매도_가능_수량_0을_반환한다() {
		/* given */
		String uri = BASE_URL + PATH + "?symbol=AAPL";
		TossSellableQuantityResponse expected = new TossSellableQuantityResponse(
			new TossSellableQuantityResponse.TossSellableQuantity(BigDecimal.ZERO)
		);
		TossSellableQuantityRequest request =
			new TossSellableQuantityRequest("access-token", 1, new Symbol("AAPL"));
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
		when(properties.getFindSellableQuantityPath()).thenReturn(PATH);
		when(restTemplate.exchange(
			eq(uri),
			eq(HttpMethod.GET),
			org.mockito.ArgumentMatchers.<HttpEntity<Void>>any(),
			eq(TossSellableQuantityResponse.class)
		)).thenReturn(ResponseEntity.ok(expected));

		/* when */
		TossSellableQuantityResponse actual = tossSellableQuantityClient.findSellableQuantity(request);

		/* then */
		assertThat(actual.result().sellableQuantity()).isEqualByComparingTo(BigDecimal.ZERO);
	}

	/**
	 * 토스증권이 호출 한도 초과를 응답하면 트레이딩 예외로 변환하는지 검증합니다.
	 */
	@Test
	@DisplayName("토스증권 매도 가능 수량 API 오류를 트레이딩 예외로 변환한다")
	void 토스증권이_호출_한도_초과를_응답하면_트레이딩_예외로_변환한다() {
		/* given */
		String uri = BASE_URL + PATH + "?symbol=005930";
		TossSellableQuantityRequest request =
			new TossSellableQuantityRequest("access-token", 1, new Symbol("005930"));
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
		when(properties.getFindSellableQuantityPath()).thenReturn(PATH);
		when(restTemplate.exchange(
			eq(uri),
			eq(HttpMethod.GET),
			org.mockito.ArgumentMatchers.<HttpEntity<Void>>any(),
			eq(TossSellableQuantityResponse.class)
		)).thenThrow(HttpClientErrorException.create(
			HttpStatus.TOO_MANY_REQUESTS, "Too Many Requests", null, null, null));

		/* when */
		/* then */
		assertThatThrownBy(() -> tossSellableQuantityClient.findSellableQuantity(request))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.TOSS_RATE_LIMIT_EXCEEDED.getCode());
	}
}
