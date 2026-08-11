package kr.ai.tomas.exchange.adapter.out.cache;

import static kr.ai.tomas.exchange.adapter.out.cache.config.ExchangeRateCacheConfig.*;
import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.application.service.FindExchangeRateServiceTest;
import kr.ai.tomas.exchange.domain.ExchangeRate;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class CaffeineExchangeRateCacheAdapterTest {
	@Test
	void 환율을_1분간_캐시하고_만료시킨다() {
		/* given */
		final AtomicLong ticker = new AtomicLong();
		final Cache<ExchangeRateCacheKey, ExchangeRate> cache = Caffeine.newBuilder()
			.expireAfterWrite(TTL)
			.ticker(ticker::get)
			.build();
		final CaffeineExchangeRateCacheAdapter adapter = new CaffeineExchangeRateCacheAdapter(cache);
		final FindExchangeRateCommand savedCommand = command("1.0");
		final ExchangeRate exchangeRate = FindExchangeRateServiceTest.rate();
		log.info("Testing one-minute exchange rate cache. ttlSeconds={}", TTL.toSeconds());

		/* when */
		assertThat(adapter.find(savedCommand)).isEmpty();
		assertThat(adapter.save(savedCommand, exchangeRate)).isSameAs(exchangeRate);

		/* then */
		assertThat(adapter.find(command("1.00"))).contains(exchangeRate);
		ticker.addAndGet(Duration.ofSeconds(59).toNanos());
		assertThat(adapter.find(command("1"))).contains(exchangeRate);
		ticker.addAndGet(Duration.ofSeconds(2).toNanos());
		assertThat(adapter.find(command("1"))).isEmpty();
	}

	private static FindExchangeRateCommand command(final String amount) {
		return new FindExchangeRateCommand(Currency.USD, Currency.KRW, new BigDecimal(amount));
	}
}
