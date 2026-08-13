package kr.ai.tomas.trading.domain;

import java.time.Instant;

import kr.ai.tomas.trading.domain.type.MarketSessionType;

/**
 * 하나의 거래 세션과 그 시작·종료 시각입니다.
 *
 * <p>시각은 시간대에 의존하지 않는 {@link Instant}로 보관하므로 해외 시장의 서머타임 전환에도 비교 결과가 흔들리지 않습니다.
 *
 * @param type 거래 세션 구분
 * @param startTime 세션 시작 시각
 * @param endTime 세션 종료 시각
 */
public record MarketSession(
	MarketSessionType type,
	Instant startTime,
	Instant endTime
) {
	/**
	 * 주어진 시각이 이 세션의 진행 구간에 포함되는지 판단합니다.
	 *
	 * @param at 판단할 시각
	 * @return 시작 시각 이후이고 종료 시각 이전이면 {@code true}
	 */
	public boolean contains(final Instant at) {
		return !at.isBefore(startTime) && at.isBefore(endTime);
	}

	/**
	 * 이 세션이 주어진 시각보다 뒤에 시작하는지 판단합니다.
	 *
	 * @param at 기준 시각
	 * @return 기준 시각보다 늦게 시작하면 {@code true}
	 */
	public boolean startsAfter(final Instant at) {
		return startTime.isAfter(at);
	}
}
