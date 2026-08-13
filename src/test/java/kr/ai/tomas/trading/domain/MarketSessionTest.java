package kr.ai.tomas.trading.domain;

import static org.assertj.core.api.Assertions.*;

import java.time.Instant;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.type.MarketSessionType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarketSessionTest {
	private final MarketSession regularMarket = new MarketSession(
		MarketSessionType.REGULAR_MARKET,
		instant("2026-05-07T09:00:00+09:00"),
		instant("2026-05-07T15:30:00+09:00")
	);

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
	 * 세션 시작 시각은 진행 구간에 포함되는지 검증합니다.
	 */
	@Test
	void 세션_시작_시각이면_진행_중이다() {
		/* given */
		final Instant at = instant("2026-05-07T09:00:00+09:00");
		log.info("세션 시작 시각을 테스트합니다. at={}", at);

		/* when */
		final boolean contains = regularMarket.contains(at);

		/* then */
		assertThat(contains).isTrue();
	}

	/**
	 * 세션 종료 시각은 진행 구간에서 제외되는지 검증합니다.
	 */
	@Test
	void 세션_종료_시각이면_진행_중이_아니다() {
		/* given */
		final Instant at = instant("2026-05-07T15:30:00+09:00");
		log.info("세션 종료 시각을 테스트합니다. at={}", at);

		/* when */
		final boolean contains = regularMarket.contains(at);

		/* then */
		assertThat(contains).isFalse();
	}

	/**
	 * 세션 시작 이전 시각을 판별하는지 검증합니다.
	 */
	@Test
	void 세션_시작_이전_시각이면_이후에_시작한다() {
		/* given */
		final Instant at = instant("2026-05-07T08:00:00+09:00");
		log.info("세션 시작 이전 시각을 테스트합니다. at={}", at);

		/* when */
		/* then */
		assertThat(regularMarket.contains(at)).isFalse();
		assertThat(regularMarket.startsAfter(at)).isTrue();
	}

	/**
	 * 세션 시작 이후 시각을 판별하는지 검증합니다.
	 */
	@Test
	void 세션_시작_이후_시각이면_이후에_시작하지_않는다() {
		/* given */
		final Instant at = instant("2026-05-07T10:00:00+09:00");
		log.info("세션 시작 이후 시각을 테스트합니다. at={}", at);

		/* when */
		final boolean startsAfter = regularMarket.startsAfter(at);

		/* then */
		assertThat(startsAfter).isFalse();
	}
}
