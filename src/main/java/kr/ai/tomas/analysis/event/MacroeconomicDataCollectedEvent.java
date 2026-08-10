package kr.ai.tomas.analysis.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;

public record MacroeconomicDataCollectedEvent(
	EventTrace trace,
	String reportId,
	Instant collectedAt,
	FearAndGreedSnapshot fearAndGreed,
	List<ReferenceRateSnapshot> referenceRates
) implements TraceableEvent {
	public record FearAndGreedSnapshot(
		BigDecimal score,
		String sentiment,
		BigDecimal previousClose,
		BigDecimal previousOneWeek,
		BigDecimal previousOneMonth,
		BigDecimal previousOneYear
	) {
	}

	public record ReferenceRateSnapshot(
		String type,
		LocalDate effectiveDate,
		Map<String, BigDecimal> metrics
	) {
	}
}
