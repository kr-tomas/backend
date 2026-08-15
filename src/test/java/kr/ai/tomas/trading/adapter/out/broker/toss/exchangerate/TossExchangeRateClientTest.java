package kr.ai.tomas.trading.adapter.out.broker.toss.exchangerate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossApiExecutor;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossRequestFactory;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

@ExtendWith(MockitoExtension.class)
class TossExchangeRateClientTest {
	private static final String BASE_URL = "https://openapi.tossinvest.com";
	private static final String PATH = "/api/v1/exchange-rate";

	private TossExchangeRateClient client;

	@Mock
	private RestTemplate restTemplate;
	@Mock
	private TossBrokerProperties properties;
	@Spy
	private TossRequestFactory requestFactory = new TossRequestFactory();
	@Spy
	private TossApiExecutor apiExecutor = new TossApiExecutor(new TossErrorTranslator());

	@BeforeEach
	void 테스트_환경을_구성한다() {
		client = new TossExchangeRateClient(restTemplate, properties, requestFactory, apiExecutor);
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
		when(properties.getFindExchangeRatePath()).thenReturn(PATH);
	}

	@Test
	@DisplayName("조회 시각을 지정하면 해당 시점의 환율을 조회한다")
	void 조회_시각을_지정하면_해당_시점의_환율을_조회한다() {
		/* given */
		final OffsetDateTime dateTime = OffsetDateTime.of(2026, 3, 25, 9, 30, 15, 0, ZoneOffset.ofHours(9));
		final TossExchangeRateResponse expected = mock(TossExchangeRateResponse.class);
		final String uri = BASE_URL + PATH + "?baseCurrency=USD&quoteCurrency=KRW&dateTime=" + dateTime;
		when(restTemplate.exchange(
			eq(uri),
			eq(HttpMethod.GET),
			any(HttpEntity.class),
			eq(TossExchangeRateResponse.class)
		)).thenReturn(ResponseEntity.ok(expected));

		/* when */
		final TossExchangeRateResponse actual = client.findExchangeRate(
			new TossExchangeRateRequest("access-token", Currency.USD, Currency.KRW, dateTime));

		/* then */
		assertThat(actual).isSameAs(expected);
		assertAuthorizationHeader();
	}

	@Test
	@DisplayName("조회 시각을 지정하지 않으면 현재 시점의 환율을 조회한다")
	void 조회_시각을_지정하지_않으면_현재_시점의_환율을_조회한다() {
		/* given */
		final TossExchangeRateResponse expected = mock(TossExchangeRateResponse.class);
		final String uri = BASE_URL + PATH + "?baseCurrency=USD&quoteCurrency=KRW";
		when(restTemplate.exchange(
			eq(uri),
			eq(HttpMethod.GET),
			any(HttpEntity.class),
			eq(TossExchangeRateResponse.class)
		)).thenReturn(ResponseEntity.ok(expected));

		/* when */
		final TossExchangeRateResponse actual = client.findExchangeRate(
			new TossExchangeRateRequest("access-token", Currency.USD, Currency.KRW, null));

		/* then */
		assertThat(actual).isSameAs(expected);
		assertAuthorizationHeader();
	}

	@Test
	@DisplayName("요청 시점의 환율 정보가 없으면 환율 없음 예외로 변환한다")
	void 요청_시점의_환율_정보가_없으면_환율_없음_예외로_변환한다() {
		/* given */
		when(restTemplate.exchange(
			anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(TossExchangeRateResponse.class)
		)).thenThrow(HttpClientErrorException.create(
			HttpStatus.NOT_FOUND, "Not Found", null,
			"{\"error\":{\"code\":\"exchange-rate-not-found\"}}".getBytes(), null));

		/* when */
		/* then */
		assertThatThrownBy(() -> client.findExchangeRate(
			new TossExchangeRateRequest("access-token", Currency.USD, Currency.KRW, null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.EXCHANGE_RATE_NOT_FOUND.getCode());
	}

	@Test
	@DisplayName("지원하지 않는 통화를 조회하면 지원하지 않는 통화 예외로 변환한다")
	void 지원하지_않는_통화를_조회하면_지원하지_않는_통화_예외로_변환한다() {
		/* given */
		when(restTemplate.exchange(
			anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(TossExchangeRateResponse.class)
		)).thenThrow(HttpClientErrorException.create(
			HttpStatus.BAD_REQUEST, "Bad Request", null,
			"{\"error\":{\"code\":\"invalid-request\"}}".getBytes(), null));

		/* when */
		/* then */
		assertThatThrownBy(() -> client.findExchangeRate(
			new TossExchangeRateRequest("access-token", Currency.USD, Currency.KRW, null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.UNSUPPORTED_CURRENCY.getCode());
	}

	private void assertAuthorizationHeader() {
		final ArgumentCaptor<HttpEntity<?>> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);
		verify(restTemplate).exchange(
			anyString(), eq(HttpMethod.GET), entityCaptor.capture(), eq(TossExchangeRateResponse.class));
		assertThat(entityCaptor.getValue().getHeaders().getFirst("Authorization"))
			.isEqualTo("Bearer access-token");
	}
}
