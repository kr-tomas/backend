package kr.ai.tomas.analysis.event;

import java.time.Instant;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;

/**
 * 일일 거시경제 리포트에 필요한 분석 데이터 수집을 요청하는 이벤트입니다.
 *
 * <ul>
 *   <li>송신 서비스: {@code Reporting - CreateMacroeconomicReportService, MacroeconomicReportScheduler}</li>
 *   <li>수신 서비스: {@code Analysis - CollectMacroeconomicDataEventListener}</li>
 * </ul>
 *
 * @param trace 이벤트 추적 정보
 * @param reportId 생성할 거시경제 리포트 식별자
 * @param requestedAt 데이터 수집 요청 시각
 */
public record MacroeconomicDataRequestedEvent(EventTrace trace, String reportId, Instant requestedAt)
	implements TraceableEvent {
}
