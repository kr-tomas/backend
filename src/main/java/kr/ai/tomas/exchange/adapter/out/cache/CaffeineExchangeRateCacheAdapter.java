package kr.ai.tomas.exchange.adapter.out.cache;

import static kr.ai.tomas.exchange.adapter.out.cache.config.ExchangeRateCacheConfig.CACHE_BEAN_NAME;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.github.benmanes.caffeine.cache.Cache;

import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.application.port.out.ExchangeRateCachePort;
import kr.ai.tomas.exchange.domain.ExchangeRate;

@Component
public class CaffeineExchangeRateCacheAdapter implements ExchangeRateCachePort {
	private final Cache<ExchangeRateCacheKey, ExchangeRate> cache;

	public CaffeineExchangeRateCacheAdapter(
		@Qualifier(CACHE_BEAN_NAME) final Cache<ExchangeRateCacheKey, ExchangeRate> cache
	) {
		this.cache = cache;
	}

	@Override
	public Optional<ExchangeRate> find(final FindExchangeRateCommand command) {
		final ExchangeRate exchangeRate = cache.getIfPresent(ExchangeRateCacheKey.from(command));
		return Optional.ofNullable(exchangeRate);
	}

	@Override
	public ExchangeRate save(final FindExchangeRateCommand command, final ExchangeRate exchangeRate) {
		cache.put(ExchangeRateCacheKey.from(command), exchangeRate);
		return exchangeRate;
	}
}
