package kr.ai.tomas.trading.application.command;

import java.time.OffsetDateTime;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.domain.type.Broker;

/**
 * 증권사 환율 조회 조건입니다.
 *
 * @param broker 조회할 증권사
 * @param baseCurrency 기준 통화
 * @param quoteCurrency 표시 통화
 * @param dateTime 조회할 환율 시각, {@code null}이면 증권사가 현재 시점의 유효 환율을 반환합니다
 */
public record FindExchangeRateCommand(
	Broker broker,
	Currency baseCurrency,
	Currency quoteCurrency,
	OffsetDateTime dateTime
) {
}
