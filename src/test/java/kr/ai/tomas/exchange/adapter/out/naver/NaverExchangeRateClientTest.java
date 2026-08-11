package kr.ai.tomas.exchange.adapter.out.naver;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.exchange.adapter.out.naver.NaverExchangeRateResponse.Country;
import kr.ai.tomas.exchange.adapter.out.naver.config.NaverExchangeRateProperties;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.domain.exception.ExchangeException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class NaverExchangeRateClientTest {
	@Test
	void 네이버_환율_API를_요청_파라미터와_함께_호출한다() {
		/* given */
		final RestTemplate restTemplate = mock(RestTemplate.class);
		final NaverExchangeRateProperties properties = properties();
		final NaverExchangeRateResponse response = new NaverExchangeRateResponse(141, 1,
			List.of(new Country("1", "1 달러", "달러"), new Country("1,417.40", "1,417.40 원", "원")), "");
		when(restTemplate.getForObject(any(URI.class), eq(NaverExchangeRateResponse.class))).thenReturn(response);
		final NaverExchangeRateClient client = new NaverExchangeRateClient(restTemplate, properties);
		log.info("Testing Naver exchange rate client. baseCurrency=USD, quoteCurrency=KRW");

		/* when */
		final NaverExchangeRateResponse actual = client.findExchangeRate(command());

		/* then */
		assertThat(actual).isSameAs(response);
		final ArgumentCaptor<URI> uri = ArgumentCaptor.forClass(URI.class);
		verify(restTemplate).getForObject(uri.capture(), eq(NaverExchangeRateResponse.class));
		assertThat(uri.getValue().toString()).contains("u3=USD", "u4=KRW", "u2=1", "pkid=141");
	}

	@Test
	void 응답이_없거나_HTTP_호출이_실패하면_ExchangeException이_발생한다() {
		/* given */
		final RestTemplate restTemplate = mock(RestTemplate.class);
		final NaverExchangeRateClient client = new NaverExchangeRateClient(restTemplate, properties());
		when(restTemplate.getForObject(any(URI.class), eq(NaverExchangeRateResponse.class))).thenReturn(null);

		/* when & then */
		assertThatThrownBy(() -> client.findExchangeRate(command()))
			.isInstanceOf(ExchangeException.class).hasFieldOrPropertyWithValue("code", "EXCH00001");
		when(restTemplate.getForObject(any(URI.class), eq(NaverExchangeRateResponse.class)))
			.thenThrow(new RestClientException("failed"));
		assertThatThrownBy(() -> client.findExchangeRate(command()))
			.isInstanceOf(ExchangeException.class).hasFieldOrPropertyWithValue("code", "EXCH00002");
	}

	private static NaverExchangeRateProperties properties() {
		final NaverExchangeRateProperties properties = mock(NaverExchangeRateProperties.class);
		when(properties.getBaseUrl()).thenReturn("https://search.naver.com");
		when(properties.getPath()).thenReturn("/p/csearch/content/qapirender.nhn");
		return properties;
	}

	private static FindExchangeRateCommand command() {
		return new FindExchangeRateCommand(Currency.USD, Currency.KRW, BigDecimal.ONE);
	}
}
