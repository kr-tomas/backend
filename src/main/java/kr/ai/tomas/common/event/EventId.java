package kr.ai.tomas.common.event;

import static kr.ai.tomas.common.event.exception.EventErrorCode.*;

import java.util.regex.Pattern;
import java.util.UUID;

import kr.ai.tomas.common.event.exception.EventException;

public record EventId(String value) {
	private static final Pattern FORMAT = Pattern.compile("\\d{16}[A-Z]{4}[0-9a-f]{32}\\d{2}");
	private static final int SEQUENCE_LENGTH = 2;
	private static final int MAX_SEQUENCE = 99;

	/**
	 * 이벤트 ID 형식과 순번 범위를 검증합니다.
	 *
	 * @param value 이벤트 ID 문자열
	 */
	public EventId {
		if (value == null || !FORMAT.matcher(value).matches()) {
			throw new EventException(EVENT_ID_INVALID_FORMAT);
		}
	}

	/**
	 * 현재 이벤트 ID의 마지막 두 자리 추적 순번을 반환합니다.
	 *
	 * @return 추적 순번
	 */
	public int sequence() {
		return Integer.parseInt(value.substring(value.length() - SEQUENCE_LENGTH));
	}

	/**
	 * 동일한 원본 ID에서 추적 순번이 1 증가한 이벤트 ID를 생성합니다.
	 *
	 * @return 다음 추적 이벤트 ID
	 */
	public EventId next() {
		final int nextSequence = sequence() + 1;
		if (nextSequence > MAX_SEQUENCE) {
			throw new EventException(EVENT_TRACE_SEQUENCE_EXCEEDED);
		}
		return new EventId(value.substring(0, value.length() - SEQUENCE_LENGTH)
			+ "%02d".formatted(nextSequence));
	}

	/**
	 * 최초 발행 이벤트 ID인지 확인합니다.
	 *
	 * @return 마지막 두 자리가 00이면 true
	 */
	public boolean isOriginal() {
		return sequence() == 0;
	}

	/** 이벤트 ID에 포함된 UUID를 DB 식별자로 반환합니다. */
	public UUID uuid() {
		final String compactUuid = value.substring(20, 52);
		return UUID.fromString("%s-%s-%s-%s-%s".formatted(
			compactUuid.substring(0, 8), compactUuid.substring(8, 12),
			compactUuid.substring(12, 16), compactUuid.substring(16, 20),
			compactUuid.substring(20)));
	}

	/** 이벤트 ID에 포함된 yyyyMMdd 거래일자를 반환합니다. */
	public String transactionDate() {
		return value.substring(0, 8);
	}

	/** 이벤트 ID에 포함된 HHmmssSS 거래시간을 반환합니다. */
	public String transactionTime() {
		return value.substring(8, 16);
	}
}
