package kr.ai.tomas.eventlog.application.command;

import java.time.Instant;
import java.util.UUID;

import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;
import lombok.Builder;

@Builder
public record RecordEventExecutionCommand(
	EventTrace trace,
	EventServiceCode serviceCode,
	String eventName,
	String methodSignature,
	String methodSequenceNumber,
	UUID spanId,
	UUID parentSpanId,
	int retryAttempt,
	Instant startedAt,
	Instant completedAt,
	long elapsedMilliseconds
) implements TraceableEvent {
}
