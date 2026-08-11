package kr.ai.tomas.exchange.event;

import java.math.BigDecimal;
import java.time.Instant;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;
import kr.ai.tomas.common.currency.Currency;
import lombok.Builder;

/**
 * 외부 기관에서 조회한 환율과 환산 결과를 전달하는 이벤트입니다.
 *
 * <ul>
 *   <li>송신 서비스: {@code Exchange - CollectExchangeRateEventListener}</li>
 *   <li>수신 서비스: {@code Reporting - GeneratePortfolioReportEventListener}</li>
 * </ul>
 *
 * @param trace 이벤트 추적 정보
 * @param requestId 포트폴리오 리포트 요청 식별자
 * @param baseCurrency 환율 기준 통화
 * @param quoteCurrency 환율 상대 통화
 * @param baseAmount 환산한 기준 통화 금액
 * @param convertedAmount 환산 결과 금액
 * @param rate 적용 환율
 * @param quotedAt 환율 고시 시각
 * @param provider 환율 제공 기관
 */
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
