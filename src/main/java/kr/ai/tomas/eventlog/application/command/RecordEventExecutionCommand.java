package kr.ai.tomas.eventlog.application.command;

import java.time.Instant;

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
	Instant startedAt,
	Instant completedAt,
	long elapsedMilliseconds
) implements TraceableEvent {
}
