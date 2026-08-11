package kr.ai.tomas.trading.event;

import java.time.Instant;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;
import lombok.Builder;

/**
 * 지정한 증권 계좌의 포트폴리오 데이터 수집을 요청하는 이벤트입니다.
 *
 * <ul>
 *   <li>송신 서비스: {@code Reporting - CreatePortfolioReportService}</li>
 *   <li>수신 서비스: {@code Trading - CollectPortfolioDataEventListener}</li>
 * </ul>
 *
 * @param trace 이벤트 추적 정보
 * @param requestId 포트폴리오 리포트 요청 식별자
 * @param broker 조회할 증권사 정보
 * @param accountSequence 증권사 계좌 순번
 * @param requestedAt 포트폴리오 데이터 수집 요청 시각
 */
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
