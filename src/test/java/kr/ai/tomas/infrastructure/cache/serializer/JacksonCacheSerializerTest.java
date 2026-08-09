package kr.ai.tomas.infrastructure.cache.serializer;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class JacksonCacheSerializerTest {
	private final JacksonCacheSerializer jacksonCacheSerializer = new JacksonCacheSerializer(new ObjectMapper());

	@Test
	@DisplayName("객체를 byte 배열로 직렬화할 수 있다")
	void serialize() {
		/* given */
		TestCacheValue value = new TestCacheValue("TOSS", "access-token", 3600);
		log.info("Testing cache serialization. broker={}, expiresIn={}", value.broker(), value.expiresIn());
		/* when */
		byte[] result = jacksonCacheSerializer.serialize(value);
		log.info("Cache serialization completed. serializedBytes={}", result.length);
		/* then */
		assertThat(result).isNotEmpty();
	}

	@Test
	@DisplayName("직렬화에 실패하면 IllegalStateException이 발생한다")
	void serializeFail() throws Exception {
		/* given */
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		JacksonCacheSerializer serializer = new JacksonCacheSerializer(objectMapper);

		TestCacheValue value = new TestCacheValue("TOSS", "access-token", 3600);
		log.info("Testing serialization failure. valueType={}", value.getClass().getSimpleName());

		when(objectMapper.writeValueAsBytes(value))
			.thenThrow(mock(JacksonException.class));

		/* when & then */
		assertThatThrownBy(() -> serializer.serialize(value))
			.isInstanceOf(IllegalStateException.class)
			.hasMessage("캐시 직렬화에 실패했습니다.");
		log.info("Serialization failure was converted to IllegalStateException as expected.");
	}

	@Test
	@DisplayName("byte 배열을 객체로 역직렬화할 수 있다")
	void deserialize() {
		/* given */
		TestCacheValue value = new TestCacheValue("TOSS", "access-token", 3600);
		byte[] bytes = jacksonCacheSerializer.serialize(value);
		log.info("Testing cache deserialization. broker={}, serializedBytes={}", value.broker(), bytes.length);
		/* when */
		TestCacheValue result = jacksonCacheSerializer.deserialize(bytes, TestCacheValue.class);
		log.info("Cache deserialization completed. broker={}, expiresIn={}", result.broker(), result.expiresIn());
		/* then */
		assertThat(result)
			.isEqualTo(value);
	}

	@Test
	@DisplayName("역직렬화에 실패하면 IllegalStateException이 발생한다")
	void deserializeFail() {
		/* given */
		byte[] invalidBytes = "invalid-json".getBytes();
		log.info("Testing deserialization failure. invalidBytes={}", invalidBytes.length);
		/* when & then */
		assertThatThrownBy(() -> jacksonCacheSerializer.deserialize(invalidBytes, TestCacheValue.class))
			.isInstanceOf(IllegalStateException.class)
			.hasMessage("캐시 역직렬화에 실패했습니다.");
		log.info("Deserialization failure was converted to IllegalStateException as expected.");
	}

	private record TestCacheValue(
		String broker,
		String accessToken,
		int expiresIn
	) {
	}
}
