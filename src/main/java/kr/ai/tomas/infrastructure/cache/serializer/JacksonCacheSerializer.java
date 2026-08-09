package kr.ai.tomas.infrastructure.cache.serializer;

import kr.ai.tomas.infrastructure.CacheSerializer;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

public class JacksonCacheSerializer implements CacheSerializer {

	private final ObjectMapper objectMapper;

	/**
	 * 캐시 값의 직렬화와 역직렬화에 사용할 Jackson 객체 매퍼로 직렬화기를 생성합니다.
	 *
	 * @param objectMapper 캐시 값을 변환할 객체 매퍼
	 */
	public JacksonCacheSerializer(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	/**
	 * 주어진 값을 Jackson을 사용해 바이트 배열로 직렬화합니다.
	 *
	 * @param value 직렬화할 값
	 * @param <T> 직렬화할 값의 타입
	 * @return 직렬화된 바이트 배열
	 * @throws IllegalStateException Jackson이 값을 직렬화하지 못한 경우
	 */
	@Override
	public <T> byte[] serialize(final T value) {
		try {
			return objectMapper.writeValueAsBytes(value);
		} catch (JacksonException exception) {
			throw new IllegalStateException("캐시 직렬화에 실패했습니다.", exception);
		}
	}

	/**
	 * Jackson을 사용해 바이트 배열을 지정된 타입의 객체로 역직렬화합니다.
	 *
	 * @param bytes 역직렬화할 바이트 배열
	 * @param type 역직렬화 결과의 클래스
	 * @param <T> 역직렬화 결과의 타입
	 * @return 역직렬화된 객체
	 * @throws IllegalStateException Jackson이 바이트 배열을 역직렬화하지 못한 경우
	 */
	@Override
	public <T> T deserialize(final byte[] bytes, final Class<T> type) {
		try {
			return objectMapper.readValue(bytes, type);
		} catch (JacksonException exception) {
			throw new IllegalStateException("캐시 역직렬화에 실패했습니다.", exception);
		}
	}
}