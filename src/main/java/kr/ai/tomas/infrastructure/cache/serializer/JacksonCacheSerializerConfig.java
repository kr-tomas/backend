package kr.ai.tomas.infrastructure.cache.serializer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.ObjectMapper;

@Configuration
public class JacksonCacheSerializerConfig {
	@Bean
	public JacksonCacheSerializer jacksonCacheSerializer() {
		return new JacksonCacheSerializer(new ObjectMapper());
	}
}