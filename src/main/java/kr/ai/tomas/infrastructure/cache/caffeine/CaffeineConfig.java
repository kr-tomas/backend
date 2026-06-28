package kr.ai.tomas.infrastructure.cache.caffeine;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

@Configuration
public class CaffeineConfig {
	@Bean
	public Cache<String, byte[]> caffeine() {
		return Caffeine.newBuilder()
			.build();
	}
}