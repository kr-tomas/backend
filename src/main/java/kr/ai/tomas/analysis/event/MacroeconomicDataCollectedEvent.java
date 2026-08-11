package kr.ai.tomas.analysis.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;

/**
 * 거시경제 분석 데이터 수집이 완료되었음을 전달하는 이벤트입니다.
 *
 * <ul>
 *   <li>송신 서비스: {@code Analysis - CollectMacroeconomicDataEventListener}</li>
 *   <li>수신 서비스: {@code Reporting - GenerateMacroeconomicReportEventListener}</li>
 * </ul>
 *
 * @param trace 이벤트 추적 정보
 * @param reportId 생성할 거시경제 리포트 식별자
 * @param collectedAt 분석 데이터 수집 완료 시각
 * @param fearAndGreed 공포·탐욕 지수 스냅샷
 * @param referenceRates 기준금리 스냅샷 목록
 */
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
