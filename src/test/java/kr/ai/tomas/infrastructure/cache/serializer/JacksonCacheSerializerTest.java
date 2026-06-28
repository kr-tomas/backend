package kr.ai.tomas.infrastructure.cache.serializer;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

class JacksonCacheSerializerTest {
	private final JacksonCacheSerializer jacksonCacheSerializer = new JacksonCacheSerializer(new ObjectMapper());

	@Test
	@DisplayName("객체를 byte 배열로 직렬화할 수 있다")
	void serialize() {
		// given
		TestCacheValue value = new TestCacheValue("TOSS", "access-token", 3600);
		// when
		byte[] result = jacksonCacheSerializer.serialize(value);
		// then
		assertThat(result).isNotEmpty();
	}

	@Test
	@DisplayName("직렬화에 실패하면 IllegalStateException이 발생한다")
	void serializeFail() throws Exception {
		// given
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		JacksonCacheSerializer serializer = new JacksonCacheSerializer(objectMapper);

		TestCacheValue value = new TestCacheValue("TOSS", "access-token", 3600);

		when(objectMapper.writeValueAsBytes(value))
			.thenThrow(mock(JacksonException.class));

		// when & then
		assertThatThrownBy(() -> serializer.serialize(value))
			.isInstanceOf(IllegalStateException.class)
			.hasMessage("캐시 직렬화에 실패했습니다.");
	}

	@Test
	@DisplayName("byte 배열을 객체로 역직렬화할 수 있다")
	void deserialize() {
		// given
		TestCacheValue value = new TestCacheValue("TOSS", "access-token", 3600);
		byte[] bytes = jacksonCacheSerializer.serialize(value);
		// when
		TestCacheValue result = jacksonCacheSerializer.deserialize(bytes, TestCacheValue.class);
		// then
		assertThat(result)
			.isEqualTo(value);
	}

	@Test
	@DisplayName("역직렬화에 실패하면 IllegalStateException이 발생한다")
	void deserializeFail() {
		// given
		byte[] invalidBytes = "invalid-json".getBytes();
		// when & then
		assertThatThrownBy(() -> jacksonCacheSerializer.deserialize(invalidBytes, TestCacheValue.class))
			.isInstanceOf(IllegalStateException.class)
			.hasMessage("캐시 역직렬화에 실패했습니다.");
	}

	private record TestCacheValue(
		String broker,
		String accessToken,
		int expiresIn
	) {
	}
}