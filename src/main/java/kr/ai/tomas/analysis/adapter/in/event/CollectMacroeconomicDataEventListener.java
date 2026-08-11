package kr.ai.tomas.analysis.adapter.in.event;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.context.event.EventListener;

import kr.ai.tomas.analysis.application.port.in.FindFearAndGreedIndexUseCase;
import kr.ai.tomas.analysis.application.port.in.FindReferenceRatesUseCase;
import kr.ai.tomas.analysis.application.result.FearAndGreedIndexResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.DefaultReferenceRateResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.EFFRReferenceRateResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.ReferenceRateResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.SOFRAIReferenceRateResult;
import kr.ai.tomas.analysis.event.MacroeconomicDataCollectedEvent;
import kr.ai.tomas.analysis.event.MacroeconomicDataCollectedEvent.FearAndGreedSnapshot;
import kr.ai.tomas.analysis.event.MacroeconomicDataCollectedEvent.ReferenceRateSnapshot;
import kr.ai.tomas.analysis.event.MacroeconomicDataRequestedEvent;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.event.EventServiceCode;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Adapter(type = AdapterType.IN)
public class CollectMacroeconomicDataEventListener {
	private final FindReferenceRatesUseCase findReferenceRatesUseCase;
	private final FindFearAndGreedIndexUseCase findFearAndGreedIndexUseCase;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;

	/**
	 * 거시경제 데이터 요청 이벤트를 받아 Analysis 조회 결과 이벤트를 반환합니다.
	 *
	 * @param event 거시경제 데이터 요청 이벤트
	 * @return 조회가 완료된 거시경제 데이터 이벤트
	 */
	@EventListener
	@EventTracked(serviceCode = EventServiceCode.ANALYSIS, propagation = EventTracePropagation.NEXT)
	public MacroeconomicDataCollectedEvent collect(final MacroeconomicDataRequestedEvent event) {
		final FearAndGreedIndexResult fearAndGreed = findFearAndGreedIndexUseCase.findFearAndGreedIndex();
		final var referenceRateResult = findReferenceRatesUseCase.findReferenceRates();
		final var referenceRates = referenceRateResult.rates().stream()
			.map(this::toSnapshot)
			.toList();
		return new MacroeconomicDataCollectedEvent(
			eventTraceContext.current(), event.reportId(), Instant.now(clock), toSnapshot(fearAndGreed), referenceRates);
	}

	/** 거시경제 심리 조회 결과를 이벤트 스냅샷으로 변환합니다. */
	private FearAndGreedSnapshot toSnapshot(final FearAndGreedIndexResult result) {
		return new FearAndGreedSnapshot(result.score(), result.sentiment().name(), result.previousClose(),
			result.previousOneWeek(), result.previousOneMonth(), result.previousOneYear());
	}

	/** 기준금리 조회 결과를 값이 비어 있지 않은 지표 맵으로 변환합니다. */
	private ReferenceRateSnapshot toSnapshot(final ReferenceRateResult rate) {
		final Map<String, BigDecimal> metrics = new LinkedHashMap<>();
		if (rate instanceof SOFRAIReferenceRateResult sofrai) {
			put(metrics, new RateMetric("30일 평균", sofrai.average30day()));
			put(metrics, new RateMetric("90일 평균", sofrai.average90day()));
			put(metrics, new RateMetric("180일 평균", sofrai.average180day()));
			put(metrics, new RateMetric("지수", sofrai.index()));
		} else if (rate instanceof EFFRReferenceRateResult effr) {
			putStandardMetrics(metrics, new StandardRateMetrics(effr.percentRate(), effr.percentPercentile1(),
				effr.percentPercentile25(), effr.percentPercentile75(), effr.percentPercentile99(),
				effr.volumeInBillions()));
			put(metrics, new RateMetric("목표금리 하단", effr.targetRateFrom()));
			put(metrics, new RateMetric("목표금리 상단", effr.targetRateTo()));
		} else {
			final DefaultReferenceRateResult standard = (DefaultReferenceRateResult)rate;
			putStandardMetrics(metrics, new StandardRateMetrics(standard.percentRate(), standard.percentPercentile1(),
				standard.percentPercentile25(), standard.percentPercentile75(), standard.percentPercentile99(),
				standard.volumeInBillions()));
		}
		return new ReferenceRateSnapshot(rate.type().name(), rate.effectiveDate(), Map.copyOf(metrics));
	}

	/** 일반 기준금리 지표를 맵에 추가합니다. */
	private void putStandardMetrics(
		final Map<String, BigDecimal> metrics,
		final StandardRateMetrics standard
	) {
		put(metrics, new RateMetric("금리", standard.rate()));
		put(metrics, new RateMetric("1백분위", standard.percentile1()));
		put(metrics, new RateMetric("25백분위", standard.percentile25()));
		put(metrics, new RateMetric("75백분위", standard.percentile75()));
		put(metrics, new RateMetric("99백분위", standard.percentile99()));
		put(metrics, new RateMetric("거래량(십억 달러)", standard.volume()));
	}

	/** null이 아닌 지표만 맵에 추가합니다. */
	private void put(final Map<String, BigDecimal> metrics, final RateMetric metric) {
		if (metric.value() != null) {
			metrics.put(metric.name(), metric.value());
		}
	}

	private record StandardRateMetrics(
		BigDecimal rate,
		BigDecimal percentile1,
		BigDecimal percentile25,
		BigDecimal percentile75,
		BigDecimal percentile99,
		BigDecimal volume
	) {
	}

	private record RateMetric(String name, BigDecimal value) {
	}
}
