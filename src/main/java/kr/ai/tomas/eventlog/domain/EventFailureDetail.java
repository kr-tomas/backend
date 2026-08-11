package kr.ai.tomas.eventlog.domain;

import lombok.Builder;

@Builder
public record EventFailureDetail(
	String errorCode,
	String exceptionType,
	String errorMessage,
	String stackTrace
) {
}
