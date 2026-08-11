package kr.ai.tomas.exchange.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.application.port.out.ExchangeRatePort;
import kr.ai.tomas.exchange.application.port.out.ExchangeRateCachePort;
import kr.ai.tomas.exchange.domain.ExchangeRate;

public class FindExchangeRateServiceTest {
	@Test
	void 캐시가_없으면_환율을_조회하고_저장한다() {
		/* given */
		final ExchangeRatePort port = mock(ExchangeRatePort.class);
		final ExchangeRateCachePort cachePort = mock(ExchangeRateCachePort.class);
		final FindExchangeRateCommand command = new FindExchangeRateCommand(Currency.USD, Currency.KRW, BigDecimal.ONE);
		final ExchangeRate expected = rate();
		when(cachePort.find(command)).thenReturn(Optional.empty());
		when(port.findExchangeRate(command)).thenReturn(expected);
		when(cachePort.save(command, expected)).thenReturn(expected);

		/* when & then */
		assertThat(new FindExchangeRateService(port, cachePort).findExchangeRate(command)).isSameAs(expected);
		verify(port).findExchangeRate(command);
		verify(cachePort).save(command, expected);
	}

	@Test
	void 캐시가_있으면_외부_환율을_조회하지_않는다() {
		/* given */
		final ExchangeRatePort port = mock(ExchangeRatePort.class);
		final ExchangeRateCachePort cachePort = mock(ExchangeRateCachePort.class);
		final FindExchangeRateCommand command = new FindExchangeRateCommand(Currency.USD, Currency.KRW, BigDecimal.ONE);
		final ExchangeRate cached = rate();
		when(cachePort.find(command)).thenReturn(Optional.of(cached));

		/* when & then */
		assertThat(new FindExchangeRateService(port, cachePort).findExchangeRate(command)).isSameAs(cached);
		verifyNoInteractions(port);
		verify(cachePort, never()).save(any(), any());
	}

	public static ExchangeRate rate() {
		return ExchangeRate.builder().baseCurrency(Currency.USD).quoteCurrency(Currency.KRW)
			.baseAmount(BigDecimal.ONE).convertedAmount(new BigDecimal("1417.40"))
			.rate(new BigDecimal("1417.40")).quotedAt(Instant.parse("2026-08-10T03:00:00Z"))
			.provider("NAVER").build();
	}
}
