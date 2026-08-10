package kr.ai.tomas.common.event.exception;

import kr.ai.tomas.common.execption.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EventErrorCode implements GlobalErrorCode {
	EVENT_ID_INVALID_FORMAT("EVNT00001", "이벤트 ID 형식이 올바르지 않습니다."),
	EVENT_TRACE_SEQUENCE_EXCEEDED("EVNT00002", "이벤트 추적 순번은 99를 초과할 수 없습니다."),
	EVENT_SERVICE_CODE_REQUIRED("EVNT00003", "이벤트 서비스 코드는 필수입니다."),
	EVENT_SERVICE_CODE_INVALID_FORMAT("EVNT00004", "이벤트 서비스 코드는 영문 대문자 4자리여야 합니다."),
	EVENT_TRACE_ID_REQUIRED("EVNT00005", "이벤트 ID와 trzId는 필수입니다."),
	ORIGINAL_EVENT_ID_INVALID("EVNT00006", "원본 이벤트 ID의 추적 순번은 00이어야 합니다."),
	EVENT_TRACE_MISMATCH("EVNT00007", "이벤트 ID와 trzId는 동일한 이벤트 체인이어야 합니다."),
	EVENT_TRACE_CONTEXT_NOT_FOUND("EVNT00008", "현재 이벤트 추적 컨텍스트를 찾을 수 없습니다."),
	EVENT_TRACE_SOURCE_NOT_FOUND("EVNT00009", "이벤트 추적 어노테이션을 적용할 이벤트 인자를 찾을 수 없습니다."),
	TRANSACTION_EVENT_ID_INVALID("EVNT00010", "트랜잭션 이벤트 ID의 추적 순번은 01부터 시작해야 합니다.");

	private final String code;
	private final String message;
}
