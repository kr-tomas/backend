package kr.ai.tomas.analysis.adapter.in.event;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.analysis.application.port.in.FindFearAndGreedIndexUseCase;
import kr.ai.tomas.analysis.application.port.in.FindReferenceRatesUseCase;
import kr.ai.tomas.analysis.application.result.FearAndGreedIndexResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.DefaultReferenceRateResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.EFFRReferenceRateResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.SOFRAIReferenceRateResult;
import kr.ai.tomas.analysis.domain.type.MarketSentiment;
import kr.ai.tomas.analysis.domain.type.ReferenceRateType;
import kr.ai.tomas.analysis.event.MacroeconomicDataCollectedEvent;
import kr.ai.tomas.analysis.event.MacroeconomicDataRequestedEvent;
import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class CollectMacroeconomicDataEventListenerTest {
	/** Analysis 조회 결과를 빈 값 없는 이벤트 스냅샷으로 변환하는지 검증합니다. */
	@Test
	void 거시경제_데이터를_조회하고_수집_완료_이벤트를_반환한다() {
		/* given */
		final FindReferenceRatesUseCase ratesUseCase = mock(FindReferenceRatesUseCase.class);
		final FindFearAndGreedIndexUseCase indexUseCase = mock(FindFearAndGreedIndexUseCase.class);
		final Instant now = Instant.parse("2026-08-10T03:00:00Z");
		when(indexUseCase.findFearAndGreedIndex()).thenReturn(new FearAndGreedIndexResult(
			bd("67.5"), MarketSentiment.GREED, bd("65"), bd("60"), bd("55"), bd("40"), List.of()));
		when(ratesUseCase.findReferenceRates()).thenReturn(new ReferenceRatesResult(List.of(
			new EFFRReferenceRateResult(ReferenceRateType.EFFR, date(), bd("3.63"), bd("3.60"),
				bd("3.62"), bd("3.63"), bd("3.65"), bd("113"), bd("3.50"), bd("3.75")),
			new SOFRAIReferenceRateResult(ReferenceRateType.SOFRAI, date(), bd("3.62"), bd("3.63"),
				bd("3.66"), bd("1.25")),
			new DefaultReferenceRateResult(ReferenceRateType.SOFR, date(), bd("3.65"), null,
				bd("3.63"), bd("3.70"), bd("3.73"), bd("3055")))));
		final EventTraceContext traceContext = new EventTraceContext();
		final var listener = new CollectMacroeconomicDataEventListener(
			ratesUseCase, indexUseCase, traceContext, Clock.fixed(now, ZoneOffset.UTC));
		final String reportId = UUID.randomUUID().toString();
		final EventTrace trace = EventTrace.original(new EventId(
			"2026081003000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00"));
		traceContext.push(trace.next());
		log.info("Testing macroeconomic collection event. reportId={}", reportId);

		/* when */
		final MacroeconomicDataCollectedEvent result = listener.collect(
			new MacroeconomicDataRequestedEvent(trace, reportId, now.minusSeconds(1)));
		traceContext.pop();

		/* then */
		assertThat(result.reportId()).isEqualTo(reportId);
		assertThat(result.traceOrgEventId()).isEqualTo(trace.orgEventId());
		assertThat(result.traceTrzEventIdValue()).endsWith("02");
		assertThat(result.collectedAt()).isEqualTo(now);
		assertThat(result.fearAndGreed().sentiment()).isEqualTo("GREED");
		assertThat(result.referenceRates()).hasSize(3);
		assertThat(result.referenceRates().getFirst().metrics()).containsEntry("목표금리 상단", bd("3.75"));
		assertThat(result.referenceRates().get(1).metrics()).containsEntry("지수", bd("1.25"));
		assertThat(result.referenceRates().get(2).metrics()).doesNotContainKey("1백분위");
		verify(indexUseCase).findFearAndGreedIndex();
		verify(ratesUseCase).findReferenceRates();
		log.info("Macroeconomic collection result verified. rateCount={}", result.referenceRates().size());
	}

	@Test
	void 거시경제_데이터_수집에_실패하면_예외를_전파한다() {
		final FindReferenceRatesUseCase ratesUseCase = mock(FindReferenceRatesUseCase.class);
		final FindFearAndGreedIndexUseCase indexUseCase = mock(FindFearAndGreedIndexUseCase.class);
		final IllegalStateException failure = new IllegalStateException("collection failed");
		when(indexUseCase.findFearAndGreedIndex()).thenThrow(failure);
		final var listener = new CollectMacroeconomicDataEventListener(
			ratesUseCase, indexUseCase, new EventTraceContext(), Clock.systemUTC());

		assertThatThrownBy(() -> listener.collect(new MacroeconomicDataRequestedEvent(
			EventTrace.original(new EventId("2026081003000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00")),
			"20260810-macroeconomic-report", Instant.parse("2026-08-10T03:00:00Z"))))
			.isSameAs(failure);
		verifyNoInteractions(ratesUseCase);
	}

	private static BigDecimal bd(final String value) {
		return new BigDecimal(value);
	}

	private static LocalDate date() {
		return LocalDate.parse("2026-08-07");
	}
}
