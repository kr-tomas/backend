package kr.ai.tomas.common.event;

public interface TraceableEvent {
	/**
	 * 이벤트 추적 정보를 반환합니다.
	 *
	 * @return 이벤트 추적 정보
	 */
	EventTrace trace();
}
