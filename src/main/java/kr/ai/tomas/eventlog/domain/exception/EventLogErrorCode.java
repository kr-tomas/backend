package kr.ai.tomas.eventlog.domain.exception;

import kr.ai.tomas.common.execption.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EventLogErrorCode implements GlobalErrorCode {
	ORIGINAL_EVENT_LOG_NOT_FOUND("EVLG00001", "후속 거래에 해당하는 원거래 로그를 찾을 수 없습니다."),
	METHOD_SEQUENCE_EXCEEDED("EVLG00002", "한 트랜잭션에서 기록할 수 있는 메서드 호출은 최대 99개입니다.");

	private final String code;
	private final String message;
}
