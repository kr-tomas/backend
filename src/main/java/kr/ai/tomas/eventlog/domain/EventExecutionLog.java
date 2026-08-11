package kr.ai.tomas.eventlog.domain;

import java.time.Instant;
import java.util.UUID;

import kr.ai.tomas.common.event.EventServiceCode;
import lombok.Builder;

@Builder
public record EventExecutionLog(
	String orgEventId,
	String trzEventId,
	EventServiceCode serviceCode,
	String eventName,
	String methodSignature,
	String methodSequenceNumber,
	UUID spanId,
	UUID parentSpanId,
	int retryAttempt,
	EventExecutionStatus status,
	Instant startedAt,
	Instant completedAt,
	long elapsedMilliseconds,
	EventFailureDetail failure
) {
}
