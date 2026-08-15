package kr.ai.tomas.trading.application.result;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.domain.type.Broker;

/**
 * 증권사 환율 조회 결과입니다.
 *
 * @param broker 조회한 증권사
 * @param baseCurrency 기준 통화
 * @param quoteCurrency 표시 통화
 * @param rate 매수 환율 (1 baseCurrency = ? quoteCurrency)
 * @param midRate 매매기준율
 * @param basisPoint 매매기준율 대비 basis point
 * @param rateChangeType 등락 구분
 * @param validFrom 환율 유효 시작 시각
 * @param validUntil 환율 유효 종료 시각
 */
public record ExchangeRateResult(
	Broker broker,
	Currency baseCurrency,
	Currency quoteCurrency,
	BigDecimal rate,
	BigDecimal midRate,
	BigDecimal basisPoint,
	String rateChangeType,
	OffsetDateTime validFrom,
	OffsetDateTime validUntil
) {
}
