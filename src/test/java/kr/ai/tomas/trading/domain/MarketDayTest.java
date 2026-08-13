package kr.ai.tomas.trading.domain;

import static org.assertj.core.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.type.MarketSessionType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarketDayTest {
	private final MarketDay businessDay = new MarketDay(
		LocalDate.of(2026, 5, 7),
		List.of(
			session(MarketSessionType.PRE_MARKET, "2026-05-07T08:00:00+09:00", "2026-05-07T09:00:00+09:00"),
			session(MarketSessionType.REGULAR_MARKET, "2026-05-07T09:00:00+09:00", "2026-05-07T15:30:00+09:00"),
			session(MarketSessionType.AFTER_MARKET, "2026-05-07T15:30:00+09:00", "2026-05-07T20:00:00+09:00")
		)
	);
	private final MarketDay holiday = new MarketDay(LocalDate.of(2026, 5, 5), List.of());

	/**
	 * 문자열 시각으로 거래 세션을 만듭니다.
	 *
	 * @param type 거래 세션 구분
	 * @param startTime 시작 시각 문자열
	 * @param endTime 종료 시각 문자열
	 * @return 생성된 거래 세션
	 */
	private static MarketSession session(
		final MarketSessionType type,
		final String startTime,
		final String endTime
	) {
		return new MarketSession(type, instant(startTime), instant(endTime));
	}

	/**
	 * 문자열 시각을 절대 시각으로 변환합니다.
	 *
	 * @param dateTime 오프셋을 포함한 시각 문자열
	 * @return 변환된 절대 시각
	 */
	private static Instant instant(final String dateTime) {
		return OffsetDateTime.parse(dateTime).toInstant();
	}

	/**
	 * 거래 세션 유무로 영업일을 판단하는지 검증합니다.
	 */
	@Test
	void 거래_세션이_없으면_영업일이_아니다() {
		/* given */
		log.info("영업일 판단을 테스트합니다. sessionCount={}", holiday.sessions().size());

		/* when */
		/* then */
		assertThat(businessDay.businessDay()).isTrue();
		assertThat(holiday.businessDay()).isFalse();
	}

	/**
	 * 주어진 시각에 진행 중인 세션을 찾는지 검증합니다.
	 */
	@Test
	void 진행_중인_시각이면_해당_거래_세션을_반환한다() {
		/* given */
		final Instant at = instant("2026-05-07T10:00:00+09:00");
		log.info("진행 중인 거래 세션 조회를 테스트합니다. at={}", at);

		/* when */
		final Optional<MarketSession> session = businessDay.sessionAt(at);

		/* then */
		assertThat(session).isPresent();
		assertThat(session.get().type()).isEqualTo(MarketSessionType.REGULAR_MARKET);
	}

	/**
	 * 모든 세션 밖의 시각이면 진행 중인 세션이 없는지 검증합니다.
	 */
	@Test
	void 모든_세션_밖의_시각이면_거래_세션을_반환하지_않는다() {
		/* given */
		final Instant at = instant("2026-05-07T21:00:00+09:00");
		log.info("세션 밖 시각을 테스트합니다. at={}", at);

		/* when */
		final Optional<MarketSession> session = businessDay.sessionAt(at);

		/* then */
		assertThat(session).isEmpty();
	}

	/**
	 * 세션 구분으로 거래 세션을 찾는지 검증합니다.
	 */
	@Test
	void 세션_구분으로_조회하면_해당_거래_세션을_반환한다() {
		/* given */
		log.info("세션 구분 조회를 테스트합니다. type={}", MarketSessionType.REGULAR_MARKET);

		/* when */
		final Optional<MarketSession> session = businessDay.session(MarketSessionType.REGULAR_MARKET);

		/* then */
		assertThat(session).isPresent();
		assertThat(session.get().startTime()).isEqualTo(instant("2026-05-07T09:00:00+09:00"));
		assertThat(businessDay.session(MarketSessionType.DAY_MARKET)).isEmpty();
	}

	/**
	 * 기준 시각 이후 가장 이른 세션 시작 시각을 찾는지 검증합니다.
	 */
	@Test
	void 기준_시각_이후_세션이_있으면_가장_이른_시작_시각을_반환한다() {
		/* given */
		final Instant at = instant("2026-05-07T07:00:00+09:00");
		log.info("다음 세션 시작 시각 조회를 테스트합니다. at={}", at);

		/* when */
		final Optional<Instant> openAt = businessDay.openAtAfter(at);

		/* then */
		assertThat(openAt).contains(instant("2026-05-07T08:00:00+09:00"));
	}

	/**
	 * 기준 시각 이후 세션이 없으면 빈 값을 반환하는지 검증합니다.
	 */
	@Test
	void 기준_시각_이후_세션이_없으면_빈_값을_반환한다() {
		/* given */
		final Instant at = instant("2026-05-07T23:00:00+09:00");
		log.info("남은 세션이 없는 시각을 테스트합니다. at={}", at);

		/* when */
		final Optional<Instant> openAt = businessDay.openAtAfter(at);

		/* then */
		assertThat(openAt).isEmpty();
	}
}
