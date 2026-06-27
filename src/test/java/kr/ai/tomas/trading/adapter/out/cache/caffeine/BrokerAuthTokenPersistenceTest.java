package kr.ai.tomas.trading.adapter.out.cache.caffeine;

import static org.assertj.core.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import kr.ai.tomas.infrastructure.cache.serializer.JacksonCacheSerializer;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.type.Broker;
import tools.jackson.databind.ObjectMapper;

class BrokerAuthTokenPersistenceTest {

	private final JacksonCacheSerializer jacksonCacheSerializer = new JacksonCacheSerializer(new ObjectMapper());
	private final Cache<String, byte[]> caffeineCache = Caffeine.newBuilder().build();
	private final BrokerAuthTokenPersistence brokerAuthTokenPersistence = new BrokerAuthTokenPersistence(
		jacksonCacheSerializer,
		caffeineCache
	);

	@Nested
	@DisplayName("findAuthTokenByBroker 메서드는")
	class FindAuthTokenByBrokerTest {

		@Test
		@DisplayName("캐시에 토큰이 없으면 Optional.empty를 반환한다")
		void cacheMiss() {
			/* given */
			Broker broker = Broker.TOSS;

			/* when */
			Optional<AuthTokenResult> result =
				brokerAuthTokenPersistence.findAuthTokenByBroker(broker);

			/* then */
			assertThat(result).isEmpty();
		}

		@Test
		@DisplayName("캐시에 토큰이 있으면 AuthTokenResult를 반환한다")
		void cacheHit() {
			/* given */
			Broker broker = Broker.TOSS;
			AuthTokenResult authTokenResult = new AuthTokenResult(
				Broker.TOSS,
				"access-token",
				"Bearer",
				LocalDateTime.now().plusHours(1)
			);

			byte[] token = jacksonCacheSerializer.serialize(authTokenResult);
			caffeineCache.put(broker.code(), token);

			/* when */
			Optional<AuthTokenResult> result =
				brokerAuthTokenPersistence.findAuthTokenByBroker(broker);

			/* then */
			assertThat(result).isPresent();
			assertThat(result.get()).isEqualTo(authTokenResult);
		}
	}

	@Nested
	@DisplayName("saveAuthToken 메서드는")
	class SaveAuthTokenTest {

		@Test
		@DisplayName("토큰을 캐시에 저장하고 저장한 토큰을 반환한다")
		void saveAuthToken() {
			/* given */
			Broker broker = Broker.TOSS;
			AuthTokenResult authTokenResult = new AuthTokenResult(
				Broker.TOSS,
				"access-token",
				"Bearer",
				LocalDateTime.now().plusHours(1)
			);

			/* when */
			AuthTokenResult result =
				brokerAuthTokenPersistence.saveAuthToken(broker, authTokenResult);

			/* then */
			assertThat(result).isEqualTo(authTokenResult);

			byte[] cachedToken = caffeineCache.getIfPresent(broker.code());
			assertThat(cachedToken).isNotNull();

			AuthTokenResult cachedResult =
				jacksonCacheSerializer.deserialize(cachedToken, AuthTokenResult.class);

			assertThat(cachedResult).isEqualTo(authTokenResult);
		}
	}
}