package kr.ai.tomas.infrastructure;

public interface CacheSerializer {
	/**
	 * 주어진 값을 캐시에 저장할 수 있는 바이트 배열로 직렬화합니다.
	 *
	 * @param value 직렬화할 값
	 * @param <T> 직렬화할 값의 타입
	 * @return 직렬화된 바이트 배열
	 */
	<T> byte[] serialize(T value);

	/**
	 * 캐시에 저장된 바이트 배열을 지정된 타입의 객체로 역직렬화합니다.
	 *
	 * @param bytes 역직렬화할 바이트 배열
	 * @param type 결과 객체의 클래스
	 * @param <T> 역직렬화 결과의 타입
	 * @return 역직렬화된 객체
	 */
	<T> T deserialize(byte[] bytes, Class<T> type);
}