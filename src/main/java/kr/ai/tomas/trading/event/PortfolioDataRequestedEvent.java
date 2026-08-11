package kr.ai.tomas.trading.event;

import java.time.Instant;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;
import lombok.Builder;

@Builder
public record PortfolioDataRequestedEvent(
	EventTrace trace,
	String requestId,
	BrokerSnapshot broker,
	int accountSequence,
	Instant requestedAt
)
	implements TraceableEvent {
}
