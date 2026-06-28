package kr.ai.tomas.trading.adapter.out.cache.caffeine;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.github.benmanes.caffeine.cache.Cache;

import kr.ai.tomas.infrastructure.CacheSerializer;
import kr.ai.tomas.trading.application.port.out.BrokerAuthTokenPersistencePort;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Component
public class BrokerAuthTokenAdapter implements BrokerAuthTokenPersistencePort {

	private final CacheSerializer jacksonCacheSerializer;
	private final Cache<String, byte[]> caffeineCache;

	@Override
	public Optional<AuthTokenResult> findAuthTokenByBroker(
		final Broker broker
	) {
		byte[] token = caffeineCache.getIfPresent(Broker.TOSS.code());
		if (token == null) {
			log.info("Cache miss token");
			return Optional.empty();
		}
		log.info("Cache hit token");
		return Optional.ofNullable(jacksonCacheSerializer.deserialize(token, AuthTokenResult.class));
	}

	@Override
	public AuthTokenResult saveAuthToken(
		final Broker broker,
		final AuthTokenResult authTokenResult
	) {
		byte[] token = jacksonCacheSerializer.serialize(authTokenResult);
		caffeineCache.put(broker.code(), token);
		log.info("Save auth token");
		return authTokenResult;
	}
}