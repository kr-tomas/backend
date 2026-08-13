package kr.ai.tomas.trading.domain;

import java.time.Instant;
import java.util.Optional;

import kr.ai.tomas.trading.domain.type.Market;
import kr.ai.tomas.trading.domain.type.MarketSessionType;
import kr.ai.tomas.trading.domain.type.MarketStatus;

/**
 * 한 시장의 기준 일자 운영 정보와 앞뒤 영업일 정보입니다.
 *
 * <p>다음 개장 시각은 기준 일자에 남은 거래 세션을 먼저 보고, 없으면 다음 영업일의 첫 거래 세션을 사용합니다.
 *
 * @param market 조회한 시장
 * @param today 기준 일자의 운영 정보
 * @param previousBusinessDay 직전 영업일의 운영 정보
 * @param nextBusinessDay 다음 영업일의 운영 정보
 */
public record MarketSchedule(
	Market market,
	MarketDay today,
	MarketDay previousBusinessDay,
	MarketDay nextBusinessDay
) {
	/**
	 * 주어진 시각의 시장 운영 상태를 판단합니다.
	 *
	 * @param at 판단할 시각
	 * @return 휴장일이면 휴장, 거래 세션 밖이면 폐장, 그 외에는 진행 중인 세션에 대응하는 상태
	 */
	public MarketStatus statusAt(final Instant at) {
		if (!today.businessDay()) {
			return MarketStatus.HOLIDAY;
		}

		return today.sessionAt(at)
			.map(session -> MarketStatus.from(session.type()))
			.orElse(MarketStatus.CLOSED);
	}

	/**
	 * 주어진 시각에 주문을 접수할 수 있는지 판단합니다.
	 *
	 * @param at 판단할 시각
	 * @return 거래 세션이 진행 중이면 {@code true}
	 */
	public boolean tradableAt(final Instant at) {
		return statusAt(at).tradable();
	}

	/**
	 * 주어진 시각 기준으로 다음 개장 시각을 찾습니다.
	 *
	 * @param at 기준 시각
	 * @return 다음 거래 세션 시작 시각, 없으면 빈 값
	 */
	public Optional<Instant> nextOpenAt(final Instant at) {
		return today.openAtAfter(at)
			.or(() -> nextBusinessDay.openAtAfter(at));
	}

	/**
	 * 기준 일자의 정규장 세션을 찾습니다.
	 *
	 * @return 정규장 세션, 휴장이거나 정규장이 없으면 빈 값
	 */
	public Optional<MarketSession> regularMarket() {
		return today.session(MarketSessionType.REGULAR_MARKET);
	}
}
