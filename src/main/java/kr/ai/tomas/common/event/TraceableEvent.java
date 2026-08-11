package kr.ai.tomas.common.event;

public interface TraceableEvent {
	/**
	 * 이벤트 추적 정보를 반환합니다.
	 *
	 * @return 이벤트 추적 정보
	 */
	EventTrace trace();

	/** 원본 이벤트 ID를 반환합니다. */
	default EventId traceOrgEventId() {
		return trace().orgEventId();
	}

	/** 현재 트랜잭션 이벤트 ID를 반환합니다. */
	default EventId traceTrzEventId() {
		return trace().trzEventId();
	}

	/** 원본 이벤트 ID 문자열을 반환합니다. */
	default String traceOrgEventIdValue() {
		return trace().orgEventIdValue();
	}

	/** 현재 트랜잭션 이벤트 ID 문자열을 반환합니다. */
	default String traceTrzEventIdValue() {
		return trace().trzEventIdValue();
	}

	/** 현재 트랜잭션 이벤트 순번을 반환합니다. */
	default int traceTrzEventSequence() {
		return trace().trzEventSequence();
	}
}
