package kr.ai.tomas.trading.adapter.out.broker.toss.exchangerate;

import java.time.OffsetDateTime;

import kr.ai.tomas.common.currency.Currency;

/**
 * 토스증권 환율 조회 API 호출에 필요한 인증과 조회 조건을 묶습니다.
 *
 * @param accessToken API 인증 토큰
 * @param baseCurrency 기준 통화
 * @param quoteCurrency 표시 통화
 * @param dateTime 조회할 환율 시각, {@code null}이면 현재 시점의 유효 환율을 조회합니다
 */
public record TossExchangeRateRequest(
	String accessToken,
	Currency baseCurrency,
	Currency quoteCurrency,
	OffsetDateTime dateTime
) {
}
