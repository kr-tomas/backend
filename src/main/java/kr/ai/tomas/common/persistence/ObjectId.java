package kr.ai.tomas.common.persistence;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * UUID 대용으로 쓰는 식별자 값 객체입니다. {@code 서비스코드(4)-카테고리코드(4)-타임스탬프(14)-랜덤값(11)} 형식이며
 * 신규 생성은 {@link ObjectIdGenerator}가 담당합니다.
 *
 * @param value {@code SSSS-CCCC-yyyyMMddHHmmss-랜덤11자리} 형식 문자열
 */
public record ObjectId(String value) implements Serializable, Comparable<ObjectId> {

	@Serial
	private static final long serialVersionUID = 5773267535302604457L;

	private static final Pattern PATTERN = Pattern.compile(
		"^[0-9A-Za-z]{4}-[0-9A-Za-z]{4}-[0-9A-Za-z]{14}-[0-9A-Za-z]{11}$"
	);

	/**
	 * ObjectId 형식을 검증합니다.
	 *
	 * @throws IllegalArgumentException value가 null이거나 형식에 맞지 않는 경우
	 */
	public ObjectId {
		Objects.requireNonNull(value, "ObjectId value must not be null");

		if (!PATTERN.matcher(value).matches()) {
			throw new IllegalArgumentException(
				"Invalid ObjectId format: " + value
			);
		}
	}

	/**
	 * 기존 문자열을 ObjectId로 변환합니다.
	 *
	 * @param value {@code SSSS-CCCC-yyyyMMddHHmmss-랜덤11자리} 형식 문자열
	 * @return 변환된 ObjectId
	 */
	public static ObjectId of(final String value) {
		return new ObjectId(value);
	}

	/**
	 * 서비스 코드 부분을 반환합니다.
	 *
	 * @return 서비스 코드 4자리
	 */
	public String serviceCode() {
		return value.substring(0, 4);
	}

	/**
	 * 카테고리 코드 부분을 반환합니다.
	 *
	 * @return 카테고리 코드 4자리
	 */
	public String categoryCode() {
		return value.substring(5, 9);
	}

	/**
	 * 타임스탬프 부분을 반환합니다.
	 *
	 * @return {@link TimestampMode#HIDDEN}이면 해시값, {@link TimestampMode#VISIBLE}이면 yyyyMMddHHmmss
	 */
	public String timePart() {
		return value.substring(10, 24);
	}

	/**
	 * 랜덤값 부분을 반환합니다.
	 *
	 * @return 랜덤 base62 11자리
	 */
	public String randomPart() {
		return value.substring(25, 36);
	}

	/**
	 * 문자열 값을 기준으로 사전순 비교합니다.
	 *
	 * @param other 비교 대상 ObjectId
	 * @return 사전순 비교 결과
	 */
	@Override
	public int compareTo(final ObjectId other) {
		return this.value.compareTo(other.value);
	}

	/**
	 * ObjectId의 문자열 표현을 반환합니다.
	 *
	 * @return value와 동일한 문자열
	 */
	@Override
	public String toString() {
		return value;
	}
}
