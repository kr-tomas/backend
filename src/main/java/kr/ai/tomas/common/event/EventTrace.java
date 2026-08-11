package kr.ai.tomas.common.event;

import static kr.ai.tomas.common.event.exception.EventErrorCode.*;

import kr.ai.tomas.common.event.exception.EventException;

public record EventTrace(EventId orgEventId, EventId trzEventId) {
	private static final int SEQUENCE_LENGTH = 2;

	/**
	 * 원본 이벤트 ID와 현재 추적 ID가 동일한 이벤트 체인인지 검증합니다.
	 *
	 * @param orgEventId 최초 발행 이벤트 ID
	 * @param trzEventId 현재 이벤트 단계의 추적 ID
	 */
	public EventTrace {
		if (orgEventId == null || trzEventId == null) {
			throw new EventException(EVENT_TRACE_ID_REQUIRED);
		}
		if (!orgEventId.isOriginal()) {
			throw new EventException(ORIGINAL_EVENT_ID_INVALID);
		}
		if (trzEventId.isOriginal()) {
			throw new EventException(TRANSACTION_EVENT_ID_INVALID);
		}
		final String orgEventIdValue = orgEventId.value();
		final String trzEventIdValue = trzEventId.value();
		final String eventPrefix = orgEventIdValue.substring(0, orgEventIdValue.length() - SEQUENCE_LENGTH);
		final String tracePrefix = trzEventIdValue.substring(0, trzEventIdValue.length() - SEQUENCE_LENGTH);
		if (!eventPrefix.equals(tracePrefix)) {
			throw new EventException(EVENT_TRACE_MISMATCH);
		}
	}

	/**
	 * 00 원거래 ID와 01 최초 트랜잭션 ID로 추적 정보를 생성합니다.
	 *
	 * @param eventId 마지막 두 자리가 00인 최초 이벤트 ID
	 * @return 최초 이벤트 추적 정보
	 */
	public static EventTrace original(final EventId eventId) {
		return new EventTrace(eventId, eventId.next());
	}

	/**
	 * 원본 이벤트 ID를 유지하면서 trzEventId 순번을 1 증가시킵니다.
	 *
	 * @return 다음 이벤트 추적 정보
	 */
	public EventTrace next() {
		return new EventTrace(orgEventId, trzEventId.next());
	}

	/** 원본 이벤트 ID 문자열을 반환합니다. */
	public String orgEventIdValue() {
		return orgEventId.value();
	}

	/** 현재 트랜잭션 이벤트 ID 문자열을 반환합니다. */
	public String trzEventIdValue() {
		return trzEventId.value();
	}

	/** 현재 트랜잭션 이벤트 순번을 반환합니다. */
	public int trzEventSequence() {
		return trzEventId.sequence();
	}
}
