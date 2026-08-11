package kr.ai.tomas.exchange.event;

import java.math.BigDecimal;
import java.time.Instant;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;
import kr.ai.tomas.common.format.Currency;
import lombok.Builder;

@Builder
public record ExchangeRateCollectedEvent(
	EventTrace trace,
	String requestId,
	Currency baseCurrency,
	Currency quoteCurrency,
	BigDecimal baseAmount,
	BigDecimal convertedAmount,
	BigDecimal rate,
	Instant quotedAt,
	String provider
) implements TraceableEvent {
}
