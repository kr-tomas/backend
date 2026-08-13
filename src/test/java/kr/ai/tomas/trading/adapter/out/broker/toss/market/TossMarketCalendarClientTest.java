package kr.ai.tomas.trading.adapter.out.broker.toss.market;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.trading.adapter.out.broker.toss.TossApiExecutor;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossRequestFactory;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;

@ExtendWith(MockitoExtension.class)
class TossMarketCalendarClientTest {
	private static final String BASE_URL = "https://openapi.tossinvest.com";
	private static final String PATH = "/api/v1/market-calendar/{marketCountry}";

	private TossMarketCalendarClient client;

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
		client = new TossMarketCalendarClient(restTemplate, properties, requestFactory, apiExecutor);
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
		when(properties.getFindMarketCalendarPath()).thenReturn(PATH);
	}

	@Test
	void 국내_시장_캘린더를_조회한다() {
		/* given */
		final LocalDate baseDate = LocalDate.of(2026, 5, 7);
		final TossKrMarketCalendarResponse expected = mock(TossKrMarketCalendarResponse.class);
		when(restTemplate.exchange(
			eq(BASE_URL + "/api/v1/market-calendar/KR?date=2026-05-07"),
			eq(HttpMethod.GET),
			any(HttpEntity.class),
			eq(TossKrMarketCalendarResponse.class)
		)).thenReturn(ResponseEntity.ok(expected));

		/* when */
		final TossKrMarketCalendarResponse actual = client.findKrMarketCalendar("access-token", baseDate);

		/* then */
		assertThat(actual).isSameAs(expected);
		assertAuthorizationHeader(TossKrMarketCalendarResponse.class);
	}

	@Test
	void 미국_시장_캘린더를_현재_일자_기준으로_조회한다() {
		/* given */
		final TossUsMarketCalendarResponse expected = mock(TossUsMarketCalendarResponse.class);
		when(restTemplate.exchange(
			eq(BASE_URL + "/api/v1/market-calendar/US"),
			eq(HttpMethod.GET),
			any(HttpEntity.class),
			eq(TossUsMarketCalendarResponse.class)
		)).thenReturn(ResponseEntity.ok(expected));

		/* when */
		final TossUsMarketCalendarResponse actual = client.findUsMarketCalendar("access-token", null);

		/* then */
		assertThat(actual).isSameAs(expected);
		assertAuthorizationHeader(TossUsMarketCalendarResponse.class);
	}

	private <T> void assertAuthorizationHeader(final Class<T> responseType) {
		final ArgumentCaptor<HttpEntity<?>> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);
		verify(restTemplate).exchange(anyString(), eq(HttpMethod.GET), entityCaptor.capture(), eq(responseType));
		assertThat(entityCaptor.getValue().getHeaders().getFirst("Authorization"))
			.isEqualTo("Bearer access-token");
	}
}
