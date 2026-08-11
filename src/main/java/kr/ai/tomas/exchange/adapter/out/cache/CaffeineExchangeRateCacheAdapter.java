package kr.ai.tomas.exchange.adapter.out.cache;

import static kr.ai.tomas.exchange.adapter.out.cache.config.ExchangeRateCacheConfig.*;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.github.benmanes.caffeine.cache.Cache;

import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.application.port.out.ExchangeRateCachePort;
import kr.ai.tomas.exchange.domain.ExchangeRate;
import lombok.extern.slf4j.Slf4j;

@Slf4j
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
		log.info("Exchange rate cache {}. baseCurrency={}, quoteCurrency={}, amount={}",
			exchangeRate == null ? "miss" : "hit", command.baseCurrency(), command.quoteCurrency(), command.amount());
		return Optional.ofNullable(exchangeRate);
	}

	@Override
	public ExchangeRate save(final FindExchangeRateCommand command, final ExchangeRate exchangeRate) {
		cache.put(ExchangeRateCacheKey.from(command), exchangeRate);
		log.info("Exchange rate cached. baseCurrency={}, quoteCurrency={}, amount={}, ttlSeconds={}",
			command.baseCurrency(), command.quoteCurrency(), command.amount(), TTL.toSeconds());
		return exchangeRate;
	}
}
