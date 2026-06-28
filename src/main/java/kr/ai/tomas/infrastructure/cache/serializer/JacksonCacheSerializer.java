package kr.ai.tomas.infrastructure.cache.serializer;

import kr.ai.tomas.infrastructure.CacheSerializer;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

public class JacksonCacheSerializer implements CacheSerializer {

	private final ObjectMapper objectMapper;

	public JacksonCacheSerializer(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Override
	public <T> byte[] serialize(final T value) {
		try {
			return objectMapper.writeValueAsBytes(value);
		} catch (JacksonException exception) {
			throw new IllegalStateException("캐시 직렬화에 실패했습니다.", exception);
		}
	}

	@Override
	public <T> T deserialize(final byte[] bytes, final Class<T> type) {
		try {
			return objectMapper.readValue(bytes, type);
		} catch (JacksonException exception) {
			throw new IllegalStateException("캐시 역직렬화에 실패했습니다.", exception);
		}
	}
}