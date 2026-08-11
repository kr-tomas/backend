package kr.ai.tomas.exchange.event;

import java.math.BigDecimal;
import java.time.Instant;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;
import kr.ai.tomas.common.format.Currency;
import lombok.Builder;

@Builder
public record ExchangeRateRequestedEvent(
	EventTrace trace,
	String requestId,
	Currency baseCurrency,
	Currency quoteCurrency,
	BigDecimal amount,
	Instant requestedAt
) implements TraceableEvent {
}
