package kr.ai.tomas.infrastructure;

public interface CacheSerializer {
	<T> byte[] serialize(T value);

	<T> T deserialize(byte[] bytes, Class<T> type);
}