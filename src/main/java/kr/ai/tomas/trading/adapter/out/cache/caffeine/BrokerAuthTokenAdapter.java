package kr.ai.tomas.trading.adapter.out.cache.caffeine;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.github.benmanes.caffeine.cache.Cache;

import kr.ai.tomas.infrastructure.CacheSerializer;
import kr.ai.tomas.trading.application.port.out.BrokerAuthTokenPersistencePort;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class BrokerAuthTokenAdapter implements BrokerAuthTokenPersistencePort {

	private final CacheSerializer jacksonCacheSerializer;
	private final Cache<String, byte[]> caffeineCache;

	/**
	 * 토스증권 캐시 키로 인증 토큰을 조회하고 역직렬화합니다.
	 *
	 * @param broker 조회 대상 브로커(현재 구현에서는 캐시 키 선택에 사용하지 않음)
	 * @return 캐시에 토큰이 있으면 역직렬화된 인증 토큰, 없으면 빈 값
	 */
	@Override
	public Optional<AuthTokenResult> findAuthTokenByBroker(
		final Broker broker,
		final String credentialId
	) {
		byte[] token = caffeineCache.getIfPresent(cacheKey(broker, credentialId));
		if (token == null) {
			return Optional.empty();
		}
		return Optional.ofNullable(jacksonCacheSerializer.deserialize(token, AuthTokenResult.class));
	}

	/**
	 * 브로커 인증 토큰을 직렬화하여 캐시에 저장합니다.
	 *
	 * @param broker 토큰을 저장할 브로커
	 * @param authTokenResult 저장할 인증 토큰
	 * @return 저장한 인증 토큰
	 */
	@Override
	public AuthTokenResult saveAuthToken(
		final Broker broker,
		final String credentialId,
		final AuthTokenResult authTokenResult
	) {
		byte[] token = jacksonCacheSerializer.serialize(authTokenResult);
		caffeineCache.put(cacheKey(broker, credentialId), token);
		return authTokenResult;
	}

	private String cacheKey(final Broker broker, final String credentialId) {
		return broker.code() + ":" + credentialId;
	}
}
