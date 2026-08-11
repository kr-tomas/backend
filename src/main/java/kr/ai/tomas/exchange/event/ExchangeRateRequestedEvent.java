package kr.ai.tomas.exchange.event;

import java.math.BigDecimal;
import java.time.Instant;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;
import kr.ai.tomas.common.currency.Currency;
import lombok.Builder;

/**
 * 포트폴리오 금액 환산에 사용할 기준 통화와 상대 통화의 환율 조회를 요청하는 이벤트입니다.
 *
 * <ul>
 *   <li>송신 서비스: {@code Reporting - RequestPortfolioExchangeRateEventListener}</li>
 *   <li>수신 서비스: {@code Exchange - CollectExchangeRateEventListener}</li>
 * </ul>
 *
 * @param trace 이벤트 추적 정보
 * @param requestId 포트폴리오 리포트 요청 식별자
 * @param baseCurrency 환율 기준 통화
 * @param quoteCurrency 환율 상대 통화
 * @param amount 환산할 기준 통화 금액
 * @param requestedAt 환율 조회 요청 시각
 */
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
