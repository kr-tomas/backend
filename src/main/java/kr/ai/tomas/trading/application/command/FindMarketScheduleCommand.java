package kr.ai.tomas.trading.application.command;

import java.time.LocalDate;

import kr.ai.tomas.trading.domain.type.Market;

/**
 * 시장 운영 정보 조회 조건입니다.
 *
 * @param market 조회할 시장
 * @param baseDate 기준 일자, {@code null}이면 증권사가 현재 일자를 사용합니다
 */
public record FindMarketScheduleCommand(
	Market market,
	LocalDate baseDate
) {
}
