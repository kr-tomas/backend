package kr.ai.tomas.infrastructure.cache.caffeine;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

@Configuration
public class CaffeineConfig {
	private static final long MAXIMUM_AUTH_TOKEN_CACHE_SIZE = 100;

	@Bean
	@Primary
	public Cache<String, byte[]> caffeine() {
		return Caffeine.newBuilder()
			.maximumSize(MAXIMUM_AUTH_TOKEN_CACHE_SIZE)
			.build();
	}
}
