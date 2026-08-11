package kr.ai.tomas.common.retry.exception;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RetryErrorCode implements GlobalErrorCode {
	RETRY_CONFIGURATION_INVALID("RETR00001", "재시도 설정이 올바르지 않습니다."),
	RETRY_WAIT_INTERRUPTED("RETR00002", "재시도 대기 중 인터럽트가 발생했습니다."),
	ASYNC_RETRY_RETURN_TYPE_INVALID("RETR00003", "비동기 재시도 함수는 CompletableFuture를 반환해야 합니다.");

	private final String code;
	private final String message;
}
