package kr.ai.tomas.exchange.adapter.out.naver;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.exchange.adapter.out.naver.NaverExchangeRateResponse.Country;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.domain.ExchangeRate;
import kr.ai.tomas.exchange.domain.exception.ExchangeException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class NaverExchangeRateAdapterTest {
	@Test
	void 네이버_응답을_환율_도메인으로_변환한다() {
		/* given */
		final NaverExchangeRateClient client = mock(NaverExchangeRateClient.class);
		when(client.findExchangeRate(any())).thenReturn(response("1,417.40"));
		final Instant now = Instant.parse("2026-08-10T03:00:00Z");
		final NaverExchangeRateAdapter adapter = new NaverExchangeRateAdapter(
			client, Clock.fixed(now, ZoneOffset.UTC));

		/* when */
		final ExchangeRate rate = adapter.findExchangeRate(command());

		/* then */
		assertThat(rate.convertedAmount()).isEqualByComparingTo("1417.40");
		assertThat(rate.rate()).isEqualByComparingTo("1417.40000000");
		assertThat(rate.quotedAt()).isEqualTo(now);
		assertThat(rate.provider()).isEqualTo("NAVER");
		log.info("Naver exchange rate converted. rate={}, provider={}", rate.rate(), rate.provider());
	}

	@Test
	void 국가_응답이나_숫자_형식이_올바르지_않으면_ExchangeException이_발생한다() {
		/* given */
		final NaverExchangeRateClient client = mock(NaverExchangeRateClient.class);
		final NaverExchangeRateAdapter adapter = new NaverExchangeRateAdapter(client, Clock.systemUTC());

		/* when & then */
		when(client.findExchangeRate(any())).thenReturn(new NaverExchangeRateResponse(141, 0, null, ""));
		assertInvalid(() -> adapter.findExchangeRate(command()));
		when(client.findExchangeRate(any())).thenReturn(response("invalid"));
		assertInvalid(() -> adapter.findExchangeRate(command()));
	}

	private static void assertInvalid(final org.assertj.core.api.ThrowableAssert.ThrowingCallable callable) {
		assertThatThrownBy(callable).isInstanceOf(ExchangeException.class)
			.hasFieldOrPropertyWithValue("code", "EXCH00001");
	}

	private static NaverExchangeRateResponse response(final String converted) {
		return new NaverExchangeRateResponse(141, 1,
			List.of(new Country("1", "1 달러", "달러"), new Country(converted, converted + " 원", "원")), "");
	}

	private static FindExchangeRateCommand command() {
		return new FindExchangeRateCommand(Currency.USD, Currency.KRW, BigDecimal.ONE);
	}
}
