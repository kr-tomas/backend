package kr.ai.tomas.analysis.event;

import java.time.Instant;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;

public record MacroeconomicDataRequestedEvent(EventTrace trace, String reportId, Instant requestedAt)
	implements TraceableEvent {
}
