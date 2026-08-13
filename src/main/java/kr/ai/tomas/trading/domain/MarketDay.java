package kr.ai.tomas.trading.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import kr.ai.tomas.trading.domain.type.MarketSessionType;

/**
 * 특정 일자의 시장 운영 정보입니다.
 *
 * <p>거래 세션이 하나도 없으면 휴장일로 취급합니다.
 *
 * @param date 기준 일자
 * @param sessions 해당 일자에 운영하는 거래 세션 목록
 */
public record MarketDay(
	LocalDate date,
	List<MarketSession> sessions
) {
	public MarketDay {
		sessions = List.copyOf(sessions);
	}

	/**
	 * 이 일자가 영업일인지 판단합니다.
	 *
	 * @return 운영하는 거래 세션이 하나라도 있으면 {@code true}
	 */
	public boolean businessDay() {
		return !sessions.isEmpty();
	}

	/**
	 * 주어진 시각에 진행 중인 거래 세션을 찾습니다.
	 *
	 * @param at 판단할 시각
	 * @return 진행 중인 거래 세션, 없으면 빈 값
	 */
	public Optional<MarketSession> sessionAt(final Instant at) {
		return sessions.stream()
			.filter(session -> session.contains(at))
			.findFirst();
	}

	/**
	 * 지정한 구분의 거래 세션을 찾습니다.
	 *
	 * @param type 찾을 거래 세션 구분
	 * @return 해당 구분의 거래 세션, 없으면 빈 값
	 */
	public Optional<MarketSession> session(final MarketSessionType type) {
		return sessions.stream()
			.filter(session -> session.type() == type)
			.findFirst();
	}

	/**
	 * 주어진 시각 이후에 시작하는 가장 이른 거래 세션의 시작 시각을 찾습니다.
	 *
	 * @param at 기준 시각
	 * @return 다음 거래 세션 시작 시각, 없으면 빈 값
	 */
	public Optional<Instant> openAtAfter(final Instant at) {
		return sessions.stream()
			.filter(session -> session.startsAfter(at))
			.map(MarketSession::startTime)
			.min(Comparator.naturalOrder());
	}
}
