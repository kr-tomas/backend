package kr.ai.tomas.common.persistence;

import java.util.UUID;

/** UUID와 하이픈 없는 32자리 문자열을 상호 변환하는 공통 유틸리티입니다. */
public final class CompactUuid {
	private static final int COMPACT_UUID_LENGTH = 32;

	private CompactUuid() {
	}

	/**
	 * UUID를 하이픈 없는 32자리 문자열로 변환합니다.
	 *
	 * @param id 변환할 UUID
	 * @return 하이픈 없는 32자리 문자열, id가 null이면 null
	 */
	public static String compact(final UUID id) {
		return id == null ? null : id.toString().replace("-", "");
	}

	/**
	 * 하이픈 없는 32자리 문자열을 UUID로 변환합니다.
	 *
	 * @param compact 하이픈 없는 32자리 문자열
	 * @return 변환된 UUID, compact가 null이면 null
	 * @throws IllegalArgumentException compact가 32자리가 아닌 경우
	 */
	public static UUID hyphenate(final String compact) {
		if (compact == null) {
			return null;
		}
		if (compact.length() != COMPACT_UUID_LENGTH) {
			throw new IllegalArgumentException("DB UUID는 하이픈 없는 32자리여야 합니다.");
		}
		return UUID.fromString("%s-%s-%s-%s-%s".formatted(
			compact.substring(0, 8),
			compact.substring(8, 12),
			compact.substring(12, 16),
			compact.substring(16, 20),
			compact.substring(20)
		));
	}
}
