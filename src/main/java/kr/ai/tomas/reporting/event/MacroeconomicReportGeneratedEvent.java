package kr.ai.tomas.reporting.event;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;

/**
 * 거시경제 리포트 PDF 생성이 완료되었음을 전달하는 이벤트입니다.
 *
 * <ul>
 *   <li>송신 서비스: {@code Reporting - GenerateMacroeconomicReportEventListener}</li>
 *   <li>수신 서비스: {@code Reporting - SendMacroeconomicReportEmailEventListener}</li>
 * </ul>
 *
 * @param trace 이벤트 추적 정보
 * @param reportId 생성된 거시경제 리포트 식별자
 */
public record MacroeconomicReportGeneratedEvent(EventTrace trace, String reportId) implements TraceableEvent {
}
